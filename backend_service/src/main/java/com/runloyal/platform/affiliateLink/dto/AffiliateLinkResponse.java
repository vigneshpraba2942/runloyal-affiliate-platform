package com.runloyal.platform.affiliateLink.dto;

import java.time.Instant;

public record AffiliateLinkResponse(
		Long id,
		Long tenantId,
		Long affiliateId,
		Long itemId,
		Long campaignId,
		String utmSource,
		String utmCampaign,
		String targetPath,
		String fullUrl,
		String shortCode,
		Instant createdAt
) {
}

