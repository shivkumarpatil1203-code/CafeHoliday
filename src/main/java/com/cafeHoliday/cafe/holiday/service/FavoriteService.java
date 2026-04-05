package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.dto.response.MenuItemResponse;
import com.cafeHoliday.cafe.holiday.entity.Favorite;
import com.cafeHoliday.cafe.holiday.exception.BadRequestException;
import com.cafeHoliday.cafe.holiday.exception.ResourceNotFoundException;
import com.cafeHoliday.cafe.holiday.repository.FavoriteRepository;
import com.cafeHoliday.cafe.holiday.repository.MenuItemRepository;
import com.cafeHoliday.cafe.holiday.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoriteService {

	private static final Logger log = LoggerFactory.getLogger(FavoriteService.class);

	private final FavoriteRepository favoriteRepository;
	private final MenuItemRepository menuItemRepository;
	private final OrderItemRepository orderItemRepository;
	private final CurrentUserService currentUserService;

	@Transactional
	public void addFavorite(Long menuId) {
		var user = currentUserService.requireCurrentUser();
		var menuItem = menuItemRepository.findById(menuId)
				.orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
		if (favoriteRepository.existsByUserAndMenuItem(user, menuItem)) {
			throw new BadRequestException("Already in favorites");
		}
		favoriteRepository.save(Favorite.builder().user(user).menuItem(menuItem).build());
		log.info("User {} favorited menu {}", user.getEmail(), menuId);
	}

	@Transactional(readOnly = true)
	public Page<MenuItemResponse> listFavorites(Pageable pageable) {
		var user = currentUserService.requireCurrentUser();
		return favoriteRepository.findByUserOrderByCreatedAtDesc(user, pageable)
				.map(f -> toMenuResponse(f.getMenuItem()));
	}

	private MenuItemResponse toMenuResponse(com.cafeHoliday.cafe.holiday.entity.MenuItem m) {
		long orderCount = orderItemRepository.countByMenuItem(m);
		return MenuItemResponse.builder()
				.id(m.getId())
				.name(m.getName())
				.description(m.getDescription())
				.price(m.getPrice())
				.category(m.getCategory())
				.veg(m.isVeg())
				.available(m.isAvailable())
				.createdAt(m.getCreatedAt())
				.updatedAt(m.getUpdatedAt())
				.orderCount(orderCount)
				.build();
	}
}
