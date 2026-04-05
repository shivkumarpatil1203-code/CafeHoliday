package com.cafeHoliday.cafe.holiday.repository;

import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long>, JpaSpecificationExecutor<MenuItem> {

	@Query("""
			SELECT m FROM MenuItem m
			WHERE (:category IS NULL OR m.category = :category)
			AND (:veg IS NULL OR m.veg = :veg)
			AND (:minPrice IS NULL OR m.price >= :minPrice)
			AND (:maxPrice IS NULL OR m.price <= :maxPrice)
			AND (:name IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')))
			ORDER BY (SELECT COUNT(oi) FROM OrderItem oi WHERE oi.menuItem.id = m.id) DESC
			""")
	Page<MenuItem> findFilteredOrderByPopularityDesc(
			@Param("category") String category,
			@Param("veg") Boolean veg,
			@Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice,
			@Param("name") String name,
			Pageable pageable
	);

	@Query("""
			SELECT m FROM MenuItem m
			WHERE (:category IS NULL OR m.category = :category)
			AND (:veg IS NULL OR m.veg = :veg)
			AND (:minPrice IS NULL OR m.price >= :minPrice)
			AND (:maxPrice IS NULL OR m.price <= :maxPrice)
			AND (:name IS NULL OR LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')))
			ORDER BY (SELECT COUNT(oi) FROM OrderItem oi WHERE oi.menuItem.id = m.id) ASC
			""")
	Page<MenuItem> findFilteredOrderByPopularityAsc(
			@Param("category") String category,
			@Param("veg") Boolean veg,
			@Param("minPrice") BigDecimal minPrice,
			@Param("maxPrice") BigDecimal maxPrice,
			@Param("name") String name,
			Pageable pageable
	);
}
