package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.shared.Labeled;

public enum SaleStatus implements Labeled {
    DRAFT("Draft"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    SaleStatus(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
