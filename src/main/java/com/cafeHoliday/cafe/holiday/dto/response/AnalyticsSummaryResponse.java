package com.cafeHoliday.cafe.holiday.dto.response;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.util.List;

@Value
@Builder
public class AnalyticsSummaryResponse {
	long totalOrdersToday;
	BigDecimal totalRevenueToday;
	List<PopularItemDto> mostPopularItems;
	Integer peakOrderHour;
	Long peakOrderHourCount;
}
