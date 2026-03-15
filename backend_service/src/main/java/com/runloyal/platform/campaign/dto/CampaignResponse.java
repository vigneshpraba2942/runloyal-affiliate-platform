package com.runloyal.platform.campaign.dto;

import java.time.Instant;

public record CampaignResponse(
		Long id,
		Long tenantId,
		String name,
		String description,
		Instant createdAt
) {
}

