package io.github.nitbravoa92.stockpilot.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ReviseProductRequest(
        @NotBlank @Size(max = 160) String productName,
        @NotNull @PositiveOrZero Long unitPriceMinor
) {
}
