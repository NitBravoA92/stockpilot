package io.github.nitbravoa92.stockpilot.sale;

import java.util.List;

public record SaleResponse(
        long id,
        SaleStatus status,
        String statusLabel,
        PaymentMethod paymentMethod,
        String paymentMethodLabel,
        long totalMinor,
        List<SaleLineResponse> lines
) {

    public static SaleResponse from(Sale sale) {
        PaymentMethod method = sale.getPaymentMethod();
        return new SaleResponse(
                sale.getId(),
                sale.getStatus(),
                sale.getStatus().label(),
                method,
                method == null ? null : method.label(),
                sale.getTotalMinor(),
                sale.getLines().stream().map(SaleLineResponse::from).toList());
    }
}
