package io.github.nitbravoa92.stockpilot.sale;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddLineRequest(@NotNull @Positive Long productId, @NotNull @Positive Integer quantity) {
}
