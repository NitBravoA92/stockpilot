package io.github.nitbravoa92.stockpilot.inventory;

import io.github.nitbravoa92.stockpilot.catalog.Product;

public record StockLevelResponse(
        long productId,
        String sku,
        String productName,
        int quantityOnHand,
        String availabilityCode,
        String availabilityLabel
) {

    public static StockLevelResponse from(Product product, int quantityOnHand) {
        return new StockLevelResponse(
                product.getId(),
                product.getSku(),
                product.getProductName(),
                quantityOnHand,
                product.availabilityCode(),
                product.availabilityLabel());
    }
}
