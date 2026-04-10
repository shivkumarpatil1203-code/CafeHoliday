package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.config.AppProperties;
import com.cafeHoliday.cafe.holiday.dto.request.LoginRequest;
import com.cafeHoliday.cafe.holiday.dto.request.RegisterRequest;
import com.cafeHoliday.cafe.holiday.dto.response.AuthResponse;
import com.cafeHoliday.cafe.holiday.entity.User;
import com.cafeHoliday.cafe.holiday.enums.Role;
import com.cafeHoliday.cafe.holiday.exception.BadRequestException;
import com.cafeHoliday.cafe.holiday.repository.UserRepository;
import com.cafeHoliday.cafe.holiday.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AppProperties appProperties;
	private final AuthenticationManager authenticationManager;

	@Transactional
	public AuthResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email is already registered");
		}
		User user = User.builder()
				.name(request.getName())
				.email(request.getEmail().toLowerCase())
				.password(passwordEncoder.encode(request.getPassword()))
				.role(Role.ADMIN)
				.build();
		user = userRepository.save(user);
		log.info("Registered customer {}", user.getEmail());
		return buildRegisterResponse(user);
	}

	@Transactional(readOnly = true)
	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase(), request.getPassword())
		);
		User user = userRepository.findByEmail(request.getEmail().toLowerCase())
				.orElseThrow(() -> new BadRequestException("Invalid credentials"));
		log.info("User logged in {}", user.getEmail());
		return buildAuthResponse(user);
	}

	private AuthResponse buildAuthResponse(User user) {
		String token = jwtService.generateToken(user.getEmail());
		return AuthResponse.builder()
				.userId(user.getId())
				.accessToken(token)
				.tokenType("Bearer")
				.expiresInMs(appProperties.getJwt().getExpirationMs())
				.email(user.getEmail())
				.role(user.getRole().name())
				.build();
	}

	private AuthResponse buildRegisterResponse(User user) {
		return AuthResponse.builder()
				.userId(user.getId())
				.accessToken(null)
				.tokenType(null)
				.expiresInMs(0L)
				.email(user.getEmail())
				.role(user.getRole().name())
				.build();
	}
}
