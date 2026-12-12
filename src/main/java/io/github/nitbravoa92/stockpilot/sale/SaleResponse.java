package io.github.nitbravoa92.stockpilot.sale;

import java.util.List;

public record SaleResponse(
        long id,
        SaleStatus status,
        PaymentMethod paymentMethod,
        long totalMinor,
        List<SaleLineResponse> lines
) {

    public static SaleResponse from(Sale sale) {
        return new SaleResponse(
                sale.getId(),
                sale.getStatus(),
                sale.getPaymentMethod(),
                sale.getTotalMinor(),
                sale.getLines().stream().map(SaleLineResponse::from).toList());
    }
}
