package com.cafeHoliday.cafe.holiday.dto.request;

import com.cafeHoliday.cafe.holiday.enums.DiscountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class CouponRequest {

	@NotBlank
	@Size(max = 64)
	private String code;

	@NotNull
	private DiscountType discountType;

	@NotNull
	private BigDecimal discountValue;

	@NotNull
	private LocalDate expiryDate;

	@NotNull
	private Boolean active;
}
