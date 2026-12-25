package io.github.nitbravoa92.stockpilot.error;

public class SaleNotCompletedException extends BusinessException {

    public SaleNotCompletedException() {
        super(ErrorCode.SALE_NOT_COMPLETED, "Finish the sale before issuing an invoice.");
    }
}
