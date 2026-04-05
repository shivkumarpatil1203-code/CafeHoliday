package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.dto.request.MenuItemRequest;
import com.cafeHoliday.cafe.holiday.dto.response.MenuItemResponse;
import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import com.cafeHoliday.cafe.holiday.exception.ResourceNotFoundException;
import com.cafeHoliday.cafe.holiday.repository.MenuItemRepository;
import com.cafeHoliday.cafe.holiday.repository.OrderItemRepository;
import com.cafeHoliday.cafe.holiday.specification.MenuItemSpecifications;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class MenuService {

	private static final Logger log = LoggerFactory.getLogger(MenuService.class);

	private final MenuItemRepository menuItemRepository;
	private final OrderItemRepository orderItemRepository;

	@Transactional(readOnly = true)
	public Page<MenuItemResponse> listMenu(
			String search,
			String category,
			Boolean veg,
			BigDecimal minPrice,
			BigDecimal maxPrice,
			String sortParam,
			Pageable pageable
	) {
		SortSpec sortSpec = SortSpec.parse(sortParam);
		String nameFilter = search != null && !search.isBlank() ? search : null;
		String categoryFilter = category != null && !category.isBlank() ? category : null;

		Page<MenuItem> page;
		if (sortSpec.field() == SortField.POPULARITY) {
			Pageable unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
			if (sortSpec.direction() == Sort.Direction.ASC) {
				page = menuItemRepository.findFilteredOrderByPopularityAsc(
						categoryFilter, veg, minPrice, maxPrice, nameFilter, unsorted
				);
			} else {
				page = menuItemRepository.findFilteredOrderByPopularityDesc(
						categoryFilter, veg, minPrice, maxPrice, nameFilter, unsorted
				);
			}
		} else {
			Sort sort = Sort.by(sortSpec.direction(), "price");
			Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
			Specification<MenuItem> spec = MenuItemSpecifications.filtered(
					nameFilter, categoryFilter, veg, minPrice, maxPrice
			);
			page = menuItemRepository.findAll(spec, sorted);
		}
		return page.map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public MenuItemResponse getById(Long id) {
		return menuItemRepository.findById(id)
				.map(this::toResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
	}

	@Transactional
	public MenuItemResponse create(MenuItemRequest request) {
		MenuItem item = MenuItem.builder()
				.name(request.getName())
				.description(request.getDescription())
				.price(request.getPrice())
				.category(request.getCategory())
				.veg(Boolean.TRUE.equals(request.getVeg()))
				.available(Boolean.TRUE.equals(request.getAvailable()))
				.build();
		item = menuItemRepository.save(item);
		log.info("Created menu item {} ({})", item.getId(), item.getName());
		return toResponse(item);
	}

	@Transactional
	public MenuItemResponse update(Long id, MenuItemRequest request) {
		MenuItem item = menuItemRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
		item.setName(request.getName());
		item.setDescription(request.getDescription());
		item.setPrice(request.getPrice());
		item.setCategory(request.getCategory());
		item.setVeg(Boolean.TRUE.equals(request.getVeg()));
		item.setAvailable(Boolean.TRUE.equals(request.getAvailable()));
		item = menuItemRepository.save(item);
		log.info("Updated menu item {}", id);
		return toResponse(item);
	}

	@Transactional
	public void delete(Long id) {
		if (!menuItemRepository.existsById(id)) {
			throw new ResourceNotFoundException("Menu item not found");
		}
		menuItemRepository.deleteById(id);
		log.info("Deleted menu item {}", id);
	}

	private MenuItemResponse toResponse(MenuItem m) {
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

	private enum SortField {
		PRICE,
		POPULARITY
	}

	private record SortSpec(SortField field, Sort.Direction direction) {
		static SortSpec parse(String sortParam) {
			if (sortParam == null || sortParam.isBlank()) {
				return new SortSpec(SortField.PRICE, Sort.Direction.ASC);
			}
			String[] parts = sortParam.split(",");
			String field = parts[0].trim().toLowerCase();
			String dir = parts.length > 1 ? parts[1].trim().toLowerCase() : "asc";
			Sort.Direction direction = "desc".equals(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
			SortField sf = switch (field) {
				case "popularity" -> SortField.POPULARITY;
				default -> SortField.PRICE;
			};
			return new SortSpec(sf, direction);
		}
	}
}
