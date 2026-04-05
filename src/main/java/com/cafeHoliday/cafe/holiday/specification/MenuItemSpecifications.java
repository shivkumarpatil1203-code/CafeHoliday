package com.cafeHoliday.cafe.holiday.specification;

import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MenuItemSpecifications {

	public static Specification<MenuItem> filtered(
			String name,
			String category,
			Boolean veg,
			BigDecimal minPrice,
			BigDecimal maxPrice
	) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (name != null && !name.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
			}
			if (category != null && !category.isBlank()) {
				predicates.add(cb.equal(root.get("category"), category));
			}
			if (veg != null) {
				predicates.add(cb.equal(root.get("veg"), veg));
			}
			if (minPrice != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
			}
			if (maxPrice != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
			}
			if (predicates.isEmpty()) {
				return cb.conjunction();
			}
			return cb.and(predicates.toArray(Predicate[]::new));
		};
	}
}
