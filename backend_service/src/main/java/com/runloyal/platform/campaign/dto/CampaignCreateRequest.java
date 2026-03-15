package com.runloyal.platform.campaign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CampaignCreateRequest(
		@NotBlank @Size(max = 200) String name,
		@NotBlank String description
) {
}

