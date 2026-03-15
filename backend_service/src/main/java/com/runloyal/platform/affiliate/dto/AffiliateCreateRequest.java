package com.runloyal.platform.affiliate.dto;

import com.runloyal.platform.affiliate.AffiliateStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AffiliateCreateRequest(
		@NotBlank @Size(max = 200) String name,
		@NotBlank @Email @Size(max = 320) String email,
		@NotNull AffiliateStatus status
) {
}

