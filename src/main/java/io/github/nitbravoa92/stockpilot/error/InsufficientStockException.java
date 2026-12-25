package io.github.nitbravoa92.stockpilot.error;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException() {
        super(ErrorCode.INSUFFICIENT_STOCK, "There is not enough stock on hand to complete this sale.");
    }
}
