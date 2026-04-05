package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.config.AppProperties;
import com.cafeHoliday.cafe.holiday.dto.request.OrderLineRequest;
import com.cafeHoliday.cafe.holiday.dto.request.PlaceOrderRequest;
import com.cafeHoliday.cafe.holiday.dto.request.UpdateOrderStatusRequest;
import com.cafeHoliday.cafe.holiday.dto.response.InvoiceDto;
import com.cafeHoliday.cafe.holiday.dto.response.InvoiceLineDto;
import com.cafeHoliday.cafe.holiday.dto.response.OrderResponse;
import com.cafeHoliday.cafe.holiday.entity.CafeOrder;
import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import com.cafeHoliday.cafe.holiday.entity.OrderItem;
import com.cafeHoliday.cafe.holiday.entity.User;
import com.cafeHoliday.cafe.holiday.enums.DiscountType;
import com.cafeHoliday.cafe.holiday.enums.OrderStatus;
import com.cafeHoliday.cafe.holiday.exception.BadRequestException;
import com.cafeHoliday.cafe.holiday.exception.ResourceNotFoundException;
import com.cafeHoliday.cafe.holiday.repository.CafeOrderRepository;
import com.cafeHoliday.cafe.holiday.repository.CouponRepository;
import com.cafeHoliday.cafe.holiday.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

	private static final Logger log = LoggerFactory.getLogger(OrderService.class);

	private final CafeOrderRepository cafeOrderRepository;
	private final MenuItemRepository menuItemRepository;
	private final CouponRepository couponRepository;
	private final AppProperties appProperties;
	private final CurrentUserService currentUserService;

	@Transactional
	public OrderResponse placeOrder(PlaceOrderRequest request) {
		User user = currentUserService.requireCurrentUser();
		Map<Long, Integer> quantities = mergeQuantities(request.getItems());

		List<LineComputation> lines = new ArrayList<>();
		BigDecimal subtotal = BigDecimal.ZERO;
		for (Map.Entry<Long, Integer> e : quantities.entrySet()) {
			MenuItem item = menuItemRepository.findById(e.getKey())
					.orElseThrow(() -> new ResourceNotFoundException("Menu item not found: " + e.getKey()));
			if (!item.isAvailable()) {
				throw new BadRequestException("Item not available: " + item.getName());
			}
			BigDecimal lineTotal = item.getPrice().multiply(BigDecimal.valueOf(e.getValue()));
			subtotal = subtotal.add(lineTotal);
			lines.add(new LineComputation(item, e.getValue(), lineTotal));
		}

		String couponCode = request.getCouponCode() != null ? request.getCouponCode().trim() : null;
		BigDecimal discount = BigDecimal.ZERO;
		if (couponCode != null && !couponCode.isEmpty()) {
			var coupon = couponRepository.findByCodeIgnoreCase(couponCode)
					.orElseThrow(() -> new BadRequestException("Invalid coupon code"));
			validateCoupon(coupon);
			discount = computeDiscount(coupon, subtotal);
		}

		BigDecimal taxable = subtotal.subtract(discount).max(BigDecimal.ZERO);
		BigDecimal taxRate = appProperties.getInvoice().getTaxRate();
		BigDecimal tax = taxable.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
		BigDecimal total = taxable.add(tax);

		CafeOrder order = CafeOrder.builder()
				.user(user)
				.subtotal(subtotal)
				.discountAmount(discount)
				.taxAmount(tax)
				.totalAmount(total)
				.status(OrderStatus.PENDING)
				.appliedCouponCode(couponCode != null && !couponCode.isEmpty() ? couponCode : null)
				.build();

		for (LineComputation lc : lines) {
			OrderItem oi = OrderItem.builder()
					.order(order)
					.menuItem(lc.menuItem())
					.quantity(lc.quantity())
					.price(lc.menuItem().getPrice())
					.build();
			order.getItems().add(oi);
		}

		order = cafeOrderRepository.save(order);
		log.info("Order {} placed by {}", order.getId(), user.getEmail());
		return toResponse(order);
	}

	@Transactional
	public OrderResponse reorder(Long orderId) {
		User user = currentUserService.requireCurrentUser();
		CafeOrder previous = cafeOrderRepository.findByIdAndUser(orderId, user)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found"));
		previous.getItems().size();
		PlaceOrderRequest req = new PlaceOrderRequest();
		List<OrderLineRequest> lines = new ArrayList<>();
		for (OrderItem oi : previous.getItems()) {
			var line = new OrderLineRequest();
			line.setMenuItemId(oi.getMenuItem().getId());
			line.setQuantity(oi.getQuantity());
			lines.add(line);
		}
		req.setItems(lines);
		req.setCouponCode(previous.getAppliedCouponCode());
		return placeOrder(req);
	}

	@Transactional(readOnly = true)
	public Page<OrderResponse> listForCurrentUser(Pageable pageable) {
		User user = currentUserService.requireCurrentUser();
		return cafeOrderRepository.findByUserOrderByCreatedAtDesc(user, pageable).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public Page<OrderResponse> listAllOrders(Pageable pageable) {
		Pageable sorted = PageRequest.of(
				pageable.getPageNumber(),
				pageable.getPageSize(),
				Sort.by(Sort.Direction.DESC, "createdAt")
		);
		return cafeOrderRepository.findAll(sorted).map(this::toResponse);
	}

	@Transactional
	public OrderResponse updateStatus(Long orderId, UpdateOrderStatusRequest request) {
		CafeOrder order = cafeOrderRepository.findDetailedById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found"));
		order.setStatus(request.getStatus());
		order = cafeOrderRepository.save(order);
		log.info("Order {} status -> {}", orderId, request.getStatus());
		return toResponse(order);
	}

	private void validateCoupon(com.cafeHoliday.cafe.holiday.entity.Coupon coupon) {
		if (!coupon.isActive()) {
			throw new BadRequestException("Coupon is not active");
		}
		if (coupon.getExpiryDate().isBefore(LocalDate.now())) {
			throw new BadRequestException("Coupon has expired");
		}
	}

	private BigDecimal computeDiscount(com.cafeHoliday.cafe.holiday.entity.Coupon coupon, BigDecimal subtotal) {
		if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {
			BigDecimal pct = coupon.getDiscountValue().min(BigDecimal.valueOf(100));
			return subtotal.multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP).min(subtotal);
		}
		return coupon.getDiscountValue().min(subtotal);
	}

	private Map<Long, Integer> mergeQuantities(List<OrderLineRequest> items) {
		Map<Long, Integer> map = new LinkedHashMap<>();
		for (var line : items) {
			map.merge(line.getMenuItemId(), line.getQuantity(), Integer::sum);
		}
		return map;
	}

	private OrderResponse toResponse(CafeOrder order) {
		order.getItems().size();
		List<InvoiceLineDto> invoiceLines = new ArrayList<>();
		for (OrderItem oi : order.getItems()) {
			MenuItem mi = oi.getMenuItem();
			BigDecimal lineTotal = oi.getPrice().multiply(BigDecimal.valueOf(oi.getQuantity()));
			invoiceLines.add(InvoiceLineDto.builder()
					.menuItemId(mi.getId())
					.name(mi.getName())
					.quantity(oi.getQuantity())
					.unitPrice(oi.getPrice())
					.lineTotal(lineTotal)
					.build());
		}
		BigDecimal taxRate = appProperties.getInvoice().getTaxRate();
		InvoiceDto invoice = InvoiceDto.builder()
				.lines(invoiceLines)
				.subtotal(order.getSubtotal())
				.couponCode(order.getAppliedCouponCode())
				.discountAmount(order.getDiscountAmount())
				.taxableAmount(order.getSubtotal().subtract(order.getDiscountAmount()).max(BigDecimal.ZERO))
				.taxRate(taxRate)
				.taxAmount(order.getTaxAmount())
				.grandTotal(order.getTotalAmount())
				.build();

		return OrderResponse.builder()
				.id(order.getId())
				.userId(order.getUser().getId())
				.status(order.getStatus())
				.createdAt(order.getCreatedAt())
				.invoice(invoice)
				.build();
	}

	private record LineComputation(MenuItem menuItem, int quantity, BigDecimal lineTotal) {
	}
}
