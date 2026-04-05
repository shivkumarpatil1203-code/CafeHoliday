package com.cafeHoliday.cafe.holiday.controller;

import com.cafeHoliday.cafe.holiday.dto.response.MenuItemResponse;
import com.cafeHoliday.cafe.holiday.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

	private final FavoriteService favoriteService;

	@PostMapping("/{menuId}")
	@ResponseStatus(HttpStatus.CREATED)
	public void addFavorite(@PathVariable Long menuId) {
		favoriteService.addFavorite(menuId);
	}

	@GetMapping
	public Page<MenuItemResponse> list(@PageableDefault(size = 20) Pageable pageable) {
		return favoriteService.listFavorites(pageable);
	}
}
