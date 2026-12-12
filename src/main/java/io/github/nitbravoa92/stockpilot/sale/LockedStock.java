package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.error.InsufficientStockException;
import io.github.nitbravoa92.stockpilot.inventory.StockItem;

import java.util.Map;

final class LockedStock implements StockAdjuster {

    private final Map<Long, StockItem> stockByProductId;

    LockedStock(Map<Long, StockItem> stockByProductId) {
        this.stockByProductId = stockByProductId;
    }

    @Override
    public boolean hasEnoughStock(Product product, int requestedQuantity) {
        StockItem stock = stockByProductId.get(product.getId());
        return stock != null && stock.hasEnoughStock(requestedQuantity);
    }

    @Override
    public void decreaseStock(Product product, int quantity) {
        StockItem stock = stockByProductId.get(product.getId());
        if (stock == null) {
            throw new InsufficientStockException();
        }
        stock.decreaseStock(quantity);
    }
}
