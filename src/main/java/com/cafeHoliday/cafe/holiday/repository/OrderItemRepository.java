package com.cafeHoliday.cafe.holiday.repository;

import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import com.cafeHoliday.cafe.holiday.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

	long countByMenuItem(MenuItem menuItem);
}
