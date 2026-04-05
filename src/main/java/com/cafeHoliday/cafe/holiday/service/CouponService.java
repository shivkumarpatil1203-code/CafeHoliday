package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.dto.request.CouponRequest;
import com.cafeHoliday.cafe.holiday.dto.response.CouponResponse;
import com.cafeHoliday.cafe.holiday.entity.Coupon;
import com.cafeHoliday.cafe.holiday.exception.BadRequestException;
import com.cafeHoliday.cafe.holiday.exception.ResourceNotFoundException;
import com.cafeHoliday.cafe.holiday.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CouponService {

	private static final Logger log = LoggerFactory.getLogger(CouponService.class);

	private final CouponRepository couponRepository;

	@Transactional(readOnly = true)
	public Page<CouponResponse> listPaged(Pageable pageable) {
		return couponRepository.findAll(pageable).map(this::toResponse);
	}

	@Transactional
	public CouponResponse create(CouponRequest request) {
		String code = request.getCode().trim().toUpperCase();
		if (couponRepository.findByCodeIgnoreCase(code).isPresent()) {
			throw new BadRequestException("Coupon code already exists");
		}
		Coupon c = Coupon.builder()
				.code(code)
				.discountType(request.getDiscountType())
				.discountValue(request.getDiscountValue())
				.expiryDate(request.getExpiryDate())
				.active(Boolean.TRUE.equals(request.getActive()))
				.build();
		c = couponRepository.save(c);
		log.info("Coupon {} created", c.getCode());
		return toResponse(c);
	}

	@Transactional
	public CouponResponse update(Long id, CouponRequest request) {
		Coupon c = couponRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
		String code = request.getCode().trim().toUpperCase();
		couponRepository.findByCodeIgnoreCase(code).ifPresent(other -> {
			if (!other.getId().equals(id)) {
				throw new BadRequestException("Coupon code already exists");
			}
		});
		c.setCode(code);
		c.setDiscountType(request.getDiscountType());
		c.setDiscountValue(request.getDiscountValue());
		c.setExpiryDate(request.getExpiryDate());
		c.setActive(Boolean.TRUE.equals(request.getActive()));
		c = couponRepository.save(c);
		return toResponse(c);
	}

	@Transactional
	public void delete(Long id) {
		if (!couponRepository.existsById(id)) {
			throw new ResourceNotFoundException("Coupon not found");
		}
		couponRepository.deleteById(id);
		log.info("Coupon {} deleted", id);
	}

	private CouponResponse toResponse(Coupon c) {
		return CouponResponse.builder()
				.id(c.getId())
				.code(c.getCode())
				.discountType(c.getDiscountType())
				.discountValue(c.getDiscountValue())
				.expiryDate(c.getExpiryDate())
				.active(c.isActive())
				.build();
	}
}
