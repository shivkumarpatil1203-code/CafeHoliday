package com.cafeHoliday.cafe.holiday.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class PopularItemDto {
	Long menuItemId;
	String name;
	BigDecimal quantitySold;
}
