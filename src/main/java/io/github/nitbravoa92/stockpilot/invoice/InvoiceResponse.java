package io.github.nitbravoa92.stockpilot.invoice;

public record InvoiceResponse(long id, String invoiceNumber, long saleId, long totalMinor) {

    public static InvoiceResponse from(Invoice invoice) {
        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getSale().getId(),
                invoice.getTotalMinor());
    }
}
