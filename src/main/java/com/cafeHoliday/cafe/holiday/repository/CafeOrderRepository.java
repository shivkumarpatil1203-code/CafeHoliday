package com.cafeHoliday.cafe.holiday.repository;

import com.cafeHoliday.cafe.holiday.entity.CafeOrder;
import com.cafeHoliday.cafe.holiday.entity.User;
import com.cafeHoliday.cafe.holiday.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CafeOrderRepository extends JpaRepository<CafeOrder, Long> {

	Page<CafeOrder> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

	Optional<CafeOrder> findByIdAndUser(Long id, User user);

	@EntityGraph(attributePaths = {"user", "items", "items.menuItem"})
	@Query("SELECT o FROM CafeOrder o WHERE o.id = :id")
	Optional<CafeOrder> findDetailedById(@Param("id") Long id);

	@Query("""
			SELECT COUNT(o) FROM CafeOrder o
			WHERE o.createdAt >= :start AND o.createdAt < :end
			""")
	long countByCreatedAtBetween(@Param("start") Instant start, @Param("end") Instant end);

	@Query("""
			SELECT COALESCE(SUM(o.totalAmount), 0) FROM CafeOrder o
			WHERE o.createdAt >= :start AND o.createdAt < :end
			AND o.status = :status
			""")
	BigDecimal sumTotalAmountForCompletedBetween(
			@Param("start") Instant start,
			@Param("end") Instant end,
			@Param("status") OrderStatus status
	);

	@Query(value = """
			SELECT mi.id, mi.name, COALESCE(SUM(oi.quantity), 0) AS qty
			FROM order_items oi
			JOIN menu_items mi ON mi.id = oi.menu_item_id
			JOIN cafe_orders o ON o.id = oi.order_id
			WHERE o.created_at >= :start AND o.created_at < :end
			GROUP BY mi.id, mi.name
			ORDER BY qty DESC
			LIMIT :limit
			""", nativeQuery = true)
	List<Object[]> findMostPopularItemAggregates(
			@Param("start") Instant start,
			@Param("end") Instant end,
			@Param("limit") int limit
	);

	@Query(value = """
			SELECT HOUR(o.created_at) AS hr, COUNT(*) AS cnt
			FROM cafe_orders o
			WHERE o.created_at >= :start AND o.created_at < :end
			GROUP BY HOUR(o.created_at)
			ORDER BY cnt DESC
			LIMIT 1
			""", nativeQuery = true)
	List<Object[]> findPeakHourForRange(@Param("start") Instant start, @Param("end") Instant end);
}
