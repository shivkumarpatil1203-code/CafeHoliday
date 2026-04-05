package com.cafeHoliday.cafe.holiday.dto.response;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class ReviewResponse {
	Long id;
	Long userId;
	String userName;
	Long menuItemId;
	String menuItemName;
	int rating;
	String comment;
	Instant createdAt;
}
