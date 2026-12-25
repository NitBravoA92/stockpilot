package io.github.nitbravoa92.stockpilot.catalog;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ProductResponse(
        long id,
        String sku,
        String productName,
        long unitPriceMinor,
        @JsonProperty("isActive") boolean isActive,
        String availabilityCode,
        String availabilityLabel
) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getProductName(),
                product.getUnitPriceMinor(),
                product.isActive(),
                product.availabilityCode(),
                product.availabilityLabel());
    }
}
