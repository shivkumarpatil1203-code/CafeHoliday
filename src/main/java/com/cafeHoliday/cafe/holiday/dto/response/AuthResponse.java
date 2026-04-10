package com.cafeHoliday.cafe.holiday.dto.response;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuthResponse {
	Long userId;
	String accessToken;
	String tokenType;
	long expiresInMs;
	String email;
	String role;
}
