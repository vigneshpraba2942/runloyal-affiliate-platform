package com.runloyal.platform.item.dto;

import com.runloyal.platform.item.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ItemCreateRequest(
		@NotBlank @Size(max = 200) String name,
		@NotNull ItemType type,
		@NotBlank @Size(max = 100) String category,
		@NotNull @PositiveOrZero BigDecimal price
) {
}

