package com.cafeHoliday.cafe.holiday.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.Instant;

@Value
@Builder
public class MenuItemResponse {
	Long id;
	String name;
	String description;
	BigDecimal price;
	String category;
	@JsonProperty("isVeg")
	boolean veg;
	@JsonProperty("isAvailable")
	boolean available;
	Instant createdAt;
	Instant updatedAt;
	Long orderCount;
}
