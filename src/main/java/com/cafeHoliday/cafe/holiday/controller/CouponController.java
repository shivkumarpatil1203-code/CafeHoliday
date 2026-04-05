package com.cafeHoliday.cafe.holiday.controller;

import com.cafeHoliday.cafe.holiday.dto.request.CouponRequest;
import com.cafeHoliday.cafe.holiday.dto.response.CouponResponse;
import com.cafeHoliday.cafe.holiday.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coupons")
@RequiredArgsConstructor
public class CouponController {

	private final CouponService couponService;

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public Page<CouponResponse> list(@PageableDefault(size = 50) Pageable pageable) {
		return couponService.listPaged(pageable);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public CouponResponse create(@Valid @RequestBody CouponRequest request) {
		return couponService.create(request);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public CouponResponse update(@PathVariable Long id, @Valid @RequestBody CouponRequest request) {
		return couponService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		couponService.delete(id);
	}
}
