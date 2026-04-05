package com.cafeHoliday.cafe.holiday.repository;

import com.cafeHoliday.cafe.holiday.entity.Favorite;
import com.cafeHoliday.cafe.holiday.entity.MenuItem;
import com.cafeHoliday.cafe.holiday.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

	boolean existsByUserAndMenuItem(User user, MenuItem menuItem);

	Optional<Favorite> findByUserAndMenuItem(User user, MenuItem menuItem);

	Page<Favorite> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
}
