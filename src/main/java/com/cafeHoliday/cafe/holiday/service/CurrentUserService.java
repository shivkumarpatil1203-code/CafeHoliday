package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.entity.User;
import com.cafeHoliday.cafe.holiday.exception.ResourceNotFoundException;
import com.cafeHoliday.cafe.holiday.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

	private final UserRepository userRepository;

	public User requireCurrentUser() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
			throw new ResourceNotFoundException("Authenticated user not found");
		}
		String email = auth.getName();
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}
}
