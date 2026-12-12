package io.github.nitbravoa92.stockpilot.sale;

import jakarta.validation.constraints.NotNull;

public record CompleteSaleRequest(@NotNull PaymentMethod paymentMethod) {
}
