package io.github.nitbravoa92.stockpilot.error;

public class SaleNotDraftException extends BusinessException {

    public SaleNotDraftException() {
        super(ErrorCode.SALE_NOT_DRAFT, "This sale is no longer a draft, so it cannot be changed.");
    }
}
