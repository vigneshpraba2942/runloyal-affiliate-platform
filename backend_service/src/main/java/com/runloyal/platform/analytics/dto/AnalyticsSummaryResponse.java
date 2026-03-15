package com.runloyal.platform.analytics.dto;

import java.math.BigDecimal;

public record AnalyticsSummaryResponse(
		long clicks,
		long orders,
		BigDecimal revenue,
		BigDecimal commission
) {
}

