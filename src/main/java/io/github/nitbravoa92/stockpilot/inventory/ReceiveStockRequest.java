package io.github.nitbravoa92.stockpilot.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReceiveStockRequest(@NotNull @Positive Integer quantityReceived) {
}
