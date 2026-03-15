package com.runloyal.platform.tenant.dto;

import com.runloyal.platform.tenant.TenantStatus;

import java.time.Instant;

public record TenantResponse(
		Long id,
		String name,
		String domain,
		TenantStatus status,
		Instant createdAt
) {
}

