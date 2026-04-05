package com.cafeHoliday.cafe.holiday.service;

import com.cafeHoliday.cafe.holiday.dto.response.AnalyticsSummaryResponse;
import com.cafeHoliday.cafe.holiday.dto.response.PopularItemDto;
import com.cafeHoliday.cafe.holiday.enums.OrderStatus;
import com.cafeHoliday.cafe.holiday.repository.CafeOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

	private final CafeOrderRepository cafeOrderRepository;

	@Transactional(readOnly = true)
	public AnalyticsSummaryResponse summary() {
		ZoneOffset utc = ZoneOffset.UTC;
		LocalDate today = LocalDate.now(utc);
		Instant start = today.atStartOfDay().toInstant(utc);
		Instant end = today.plusDays(1).atStartOfDay().toInstant(utc);

		long totalOrders = cafeOrderRepository.countByCreatedAtBetween(start, end);
		BigDecimal revenue = cafeOrderRepository.sumTotalAmountForCompletedBetween(start, end, OrderStatus.COMPLETED);

		List<Object[]> popularRows = cafeOrderRepository.findMostPopularItemAggregates(start, end, 5);
		List<PopularItemDto> popular = new ArrayList<>();
		for (Object[] row : popularRows) {
			Long id = toLong(row[0]);
			String name = row[1] != null ? row[1].toString() : "";
			BigDecimal qty = row[2] instanceof BigDecimal bd ? bd : BigDecimal.valueOf(toLong(row[2]));
			popular.add(PopularItemDto.builder()
					.menuItemId(id)
					.name(name)
					.quantitySold(qty)
					.build());
		}

		List<Object[]> peakRows = cafeOrderRepository.findPeakHourForRange(start, end);
		Integer peakHour = null;
		Long peakCount = null;
		if (!peakRows.isEmpty()) {
			Object[] peak = peakRows.get(0);
			peakHour = toInt(peak[0]);
			peakCount = toLong(peak[1]);
		}

		return AnalyticsSummaryResponse.builder()
				.totalOrdersToday(totalOrders)
				.totalRevenueToday(revenue != null ? revenue : BigDecimal.ZERO)
				.mostPopularItems(popular)
				.peakOrderHour(peakHour)
				.peakOrderHourCount(peakCount)
				.build();
	}

	private static Long toLong(Object o) {
		if (o == null) {
			return null;
		}
		if (o instanceof Number n) {
			return n.longValue();
		}
		return Long.parseLong(o.toString());
	}

	private static int toInt(Object o) {
		if (o == null) {
			return 0;
		}
		if (o instanceof Number n) {
			return n.intValue();
		}
		return Integer.parseInt(o.toString());
	}
}
