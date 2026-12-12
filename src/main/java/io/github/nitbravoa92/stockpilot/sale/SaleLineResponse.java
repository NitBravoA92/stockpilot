package io.github.nitbravoa92.stockpilot.sale;

public record SaleLineResponse(long productId, String sku, int quantity, long unitPriceMinor) {

    public static SaleLineResponse from(SaleLine line) {
        return new SaleLineResponse(line.getProductId(), line.getSku(), line.getQuantity(), line.getUnitPriceMinor());
    }
}
