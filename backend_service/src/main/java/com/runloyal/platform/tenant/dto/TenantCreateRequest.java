package com.runloyal.platform.tenant.dto;

import com.runloyal.platform.tenant.TenantStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TenantCreateRequest(
		@NotBlank @Size(max = 200) String name,
		@NotBlank @Size(max = 100) String domain,
		@NotNull TenantStatus status
) {
}

