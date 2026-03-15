package com.runloyal.platform.affiliateLink.dto;

import jakarta.validation.constraints.NotNull;

public record AffiliateLinkCreateRequest(
		@NotNull Long tenantId,
		@NotNull Long affiliateId,
		@NotNull Long itemId,
		Long campaignId
) {
}

