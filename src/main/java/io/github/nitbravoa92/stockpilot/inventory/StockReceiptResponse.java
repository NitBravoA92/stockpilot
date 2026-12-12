package io.github.nitbravoa92.stockpilot.inventory;

public record StockReceiptResponse(long productId, int quantityOnHand) {

    public static StockReceiptResponse from(StockItem stock) {
        return new StockReceiptResponse(stock.getProduct().getId(), stock.getQuantityOnHand());
    }
}
