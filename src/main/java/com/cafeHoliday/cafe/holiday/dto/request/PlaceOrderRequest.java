package com.cafeHoliday.cafe.holiday.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PlaceOrderRequest {

	@NotEmpty
	@Valid
	private List<OrderLineRequest> items;

	private String couponCode;
}
