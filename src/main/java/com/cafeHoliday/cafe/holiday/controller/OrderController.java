package com.cafeHoliday.cafe.holiday.controller;

import com.cafeHoliday.cafe.holiday.dto.request.PlaceOrderRequest;
import com.cafeHoliday.cafe.holiday.dto.request.UpdateOrderStatusRequest;
import com.cafeHoliday.cafe.holiday.dto.response.OrderResponse;
import com.cafeHoliday.cafe.holiday.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
		return orderService.placeOrder(request);
	}

	@GetMapping("/user")
	public Page<OrderResponse> userOrders(@PageableDefault(size = 20) Pageable pageable) {
		return orderService.listForCurrentUser(pageable);
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public Page<OrderResponse> allOrders(@PageableDefault(size = 20) Pageable pageable) {
		return orderService.listAllOrders(pageable);
	}

	@PutMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateOrderStatusRequest request) {
		return orderService.updateStatus(id, request);
	}

	@PostMapping("/reorder/{orderId}")
	@ResponseStatus(HttpStatus.CREATED)
	public OrderResponse reorder(@PathVariable Long orderId) {
		return orderService.reorder(orderId);
	}
}
