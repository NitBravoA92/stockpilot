package io.github.nitbravoa92.stockpilot.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 160) String productName,
        @NotNull @PositiveOrZero Long unitPriceMinor,
        @NotNull @JsonProperty("isActive") Boolean isActive
) {
}
