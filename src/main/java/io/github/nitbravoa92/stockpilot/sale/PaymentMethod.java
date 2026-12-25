package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.shared.Labeled;

public enum PaymentMethod implements Labeled {
    CASH("Cash"),
    CARD("Card");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
