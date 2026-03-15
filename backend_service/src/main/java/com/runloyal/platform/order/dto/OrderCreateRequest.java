package com.runloyal.platform.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderCreateRequest(
		@NotNull Long tenantId,
		@NotNull Long itemId,
		@NotNull @Positive BigDecimal orderValue,
		@NotBlank String utmSource,
		@NotBlank String utmCampaign
) {
}

