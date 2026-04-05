package com.cafeHoliday.cafe.holiday.dto.response;

import com.cafeHoliday.cafe.holiday.enums.DiscountType;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.LocalDate;

@Value
@Builder
public class CouponResponse {
	Long id;
	String code;
	DiscountType discountType;
	BigDecimal discountValue;
	LocalDate expiryDate;
	boolean active;
}
