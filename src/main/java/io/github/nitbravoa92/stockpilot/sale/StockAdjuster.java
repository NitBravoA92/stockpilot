package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.catalog.Product;

public interface StockAdjuster {

    boolean hasEnoughStock(Product product, int requestedQuantity);

    void decreaseStock(Product product, int quantity);
}
