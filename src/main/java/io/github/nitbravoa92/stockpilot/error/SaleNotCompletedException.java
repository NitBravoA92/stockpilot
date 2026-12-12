package io.github.nitbravoa92.stockpilot.error;

public class SaleNotCompletedException extends BusinessException {

    public SaleNotCompletedException() {
        super(ErrorCode.SALE_NOT_COMPLETED, "Invoice requires a completed sale");
    }
}
