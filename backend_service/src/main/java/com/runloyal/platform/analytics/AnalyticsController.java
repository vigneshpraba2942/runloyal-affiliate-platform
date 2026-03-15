package com.runloyal.platform.analytics;

import com.runloyal.platform.analytics.dto.AnalyticsSummaryResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/tenants/{tenantId}/analytics")
public class AnalyticsController {

	private final AnalyticsService analyticsService;

	public AnalyticsController(AnalyticsService analyticsService) {
		this.analyticsService = analyticsService;
	}

	@GetMapping("/summary")
	public AnalyticsSummaryResponse summary(
			@PathVariable Long tenantId,
			@RequestParam(required = false) Long affiliateId,
			@RequestParam(required = false) Long campaignId,
			@RequestParam(required = false) Long itemId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
	) {
		return analyticsService.summary(tenantId, affiliateId, campaignId, itemId, from, to);
	}
}

