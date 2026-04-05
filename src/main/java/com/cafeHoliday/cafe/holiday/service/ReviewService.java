package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.dto.request.ReviewRequest;
import com.cafeHoliday.cafe.holiday.dto.response.ReviewResponse;
import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import com.cafeHoliday.cafe.holiday.entity.Review;
import com.cafeHoliday.cafe.holiday.exception.ResourceNotFoundException;
import com.cafeHoliday.cafe.holiday.repository.MenuItemRepository;
import com.cafeHoliday.cafe.holiday.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

	private static final Logger log = LoggerFactory.getLogger(ReviewService.class);

	private final ReviewRepository reviewRepository;
	private final MenuItemRepository menuItemRepository;
	private final CurrentUserService currentUserService;

	@Transactional
	public ReviewResponse create(ReviewRequest request) {
		var user = currentUserService.requireCurrentUser();
		MenuItem menuItem = null;
		if (request.getMenuItemId() != null) {
			menuItem = menuItemRepository.findById(request.getMenuItemId())
					.orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
		}
		Review review = Review.builder()
				.user(user)
				.menuItem(menuItem)
				.rating(request.getRating())
				.comment(request.getComment())
				.build();
		review = reviewRepository.save(review);
		log.info("Review {} created by {}", review.getId(), user.getEmail());
		return toResponse(review);
	}

	@Transactional(readOnly = true)
	public Page<ReviewResponse> listForMenu(Long menuId, Pageable pageable) {
		MenuItem menuItem = menuItemRepository.findById(menuId)
				.orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
		return reviewRepository.findByMenuItemOrderByCreatedAtDesc(menuItem, pageable).map(this::toResponse);
	}

	private ReviewResponse toResponse(Review r) {
		r.getUser().getName();
		return ReviewResponse.builder()
				.id(r.getId())
				.userId(r.getUser().getId())
				.userName(r.getUser().getName())
				.menuItemId(r.getMenuItem() != null ? r.getMenuItem().getId() : null)
				.menuItemName(r.getMenuItem() != null ? r.getMenuItem().getName() : null)
				.rating(r.getRating())
				.comment(r.getComment())
				.createdAt(r.getCreatedAt())
				.build();
	}
}
