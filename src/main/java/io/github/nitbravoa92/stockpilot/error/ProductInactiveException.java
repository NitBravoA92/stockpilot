package io.github.nitbravoa92.stockpilot.error;

public class ProductInactiveException extends BusinessException {

    public ProductInactiveException() {
        super(ErrorCode.PRODUCT_INACTIVE, "This product is inactive and cannot be sold.");
    }
}
