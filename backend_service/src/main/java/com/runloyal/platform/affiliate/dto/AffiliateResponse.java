package com.runloyal.platform.affiliate.dto;

import com.runloyal.platform.affiliate.AffiliateStatus;

import java.time.Instant;

public record AffiliateResponse(
		Long id,
		Long tenantId,
		String name,
		String email,
		AffiliateStatus status,
		Instant createdAt
) {
}

