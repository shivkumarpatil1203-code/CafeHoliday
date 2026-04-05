package com.cafeHoliday.cafe.holiday.dto.response;

import com.cafeHoliday.cafe.holiday.enums.OrderStatus;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class OrderResponse {
	Long id;
	Long userId;
	OrderStatus status;
	Instant createdAt;
	InvoiceDto invoice;
}
