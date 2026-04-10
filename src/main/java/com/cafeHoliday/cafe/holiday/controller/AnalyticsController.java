package com.cafeHoliday.cafe.holiday.controller;

import com.cafeHoliday.cafe.holiday.dto.response.AnalyticsSummaryResponse;
import com.cafeHoliday.cafe.holiday.service.AnalyticsService;
import lombok.RequiredArgsConstructor; 
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

	private final AnalyticsService analyticsService;

	@GetMapping("/summary")
	@PreAuthorize("hasRole('ADMIN')")
	public AnalyticsSummaryResponse summary() {
		return analyticsService.summary();
	}
}
