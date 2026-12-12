package io.github.nitbravoa92.stockpilot.error;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException() {
        super(ErrorCode.INSUFFICIENT_STOCK, "Not enough stock to complete the sale");
    }
}
