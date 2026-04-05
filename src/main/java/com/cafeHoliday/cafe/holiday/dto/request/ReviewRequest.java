package com.cafeHoliday.cafe.holiday.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequest {

	private Long menuItemId;

	@Min(1)
	@Max(5)
	private int rating;

	@Size(max = 2000)
	private String comment;
}
