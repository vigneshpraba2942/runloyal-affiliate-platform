package com.runloyal.platform.item.dto;

import com.runloyal.platform.item.ItemType;

import java.math.BigDecimal;
import java.time.Instant;

public record ItemResponse(
		Long id,
		Long tenantId,
		String name,
		ItemType type,
		String category,
		BigDecimal price,
		Instant createdAt
) {
}

