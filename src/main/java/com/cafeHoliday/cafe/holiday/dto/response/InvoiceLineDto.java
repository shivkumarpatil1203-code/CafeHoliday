package com.cafeHoliday.cafe.holiday.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class InvoiceLineDto {
	Long menuItemId;
	String name;
	int quantity;
	BigDecimal unitPrice;
	BigDecimal lineTotal;
}
