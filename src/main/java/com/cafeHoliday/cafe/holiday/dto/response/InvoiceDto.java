package com.cafeHoliday.cafe.holiday.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
public class InvoiceDto {
	List<InvoiceLineDto> lines;
	BigDecimal subtotal;
	String couponCode;
	BigDecimal discountAmount;
	BigDecimal taxableAmount;
	BigDecimal taxRate;
	BigDecimal taxAmount;
	BigDecimal grandTotal;
}
