package com.cafeHoliday.cafe.holiday.config;

import com.cafeHoliday.cafe.holiday.entity.User;
import com.cafeHoliday.cafe.holiday.enums.Role;
import com.cafeHoliday.cafe.holiday.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

	private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AppProperties appProperties;

	@Bean
	CommandLineRunner seedAdmin() {
		return args -> {
			var admin = appProperties.getAdmin();
			if (admin.getEmail() == null || admin.getEmail().isBlank()) {
				return;
			}
			if (userRepository.existsByEmail(admin.getEmail().toLowerCase())) {
				return;
			}
			User user = User.builder()
					.name(admin.getName() != null ? admin.getName() : "Admin")
					.email(admin.getEmail().toLowerCase())
					.password(passwordEncoder.encode(admin.getPassword()))
					.role(Role.ADMIN)
					.build();
			userRepository.save(user);
			log.info("Seeded admin user {}", user.getEmail());
		};
	}
}
