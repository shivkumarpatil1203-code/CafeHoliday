package com.cafeHoliday.cafe.holiday.controller;

import com.cafeHoliday.cafe.holiday.dto.request.MenuItemRequest;
import com.cafeHoliday.cafe.holiday.dto.response.MenuItemResponse;
import com.cafeHoliday.cafe.holiday.service.MenuService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

	private final MenuService menuService;

	@GetMapping
	public Page<MenuItemResponse> list(
			@RequestParam(required = false) String search,
			@RequestParam(required = false) String category,
			@RequestParam(required = false) Boolean veg,
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false, defaultValue = "price,asc") String sort,
			@PageableDefault(size = 20) Pageable pageable
	) {
		return menuService.listMenu(search, category, veg, minPrice, maxPrice, sort, pageable);
	}

	@GetMapping("/{id}")
	public MenuItemResponse getById(@PathVariable Long id) {
		return menuService.getById(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.CREATED)
	public MenuItemResponse create(@Valid @RequestBody MenuItemRequest request) {
		return menuService.create(request);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public MenuItemResponse update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
		return menuService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		menuService.delete(id);
	}
}
