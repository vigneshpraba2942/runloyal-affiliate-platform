package com.runloyal.platform.order.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderResponse(
		Long id,
		Long tenantId,
		Long affiliateId,
		Long itemId,
		Long campaignId,
		BigDecimal orderValue,
		BigDecimal commission,
		Instant occurredAt
) {
}

