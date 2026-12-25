package io.github.nitbravoa92.stockpilot.invoice;

import io.github.nitbravoa92.stockpilot.error.ConflictException;
import io.github.nitbravoa92.stockpilot.error.NotFoundException;
import io.github.nitbravoa92.stockpilot.error.SaleNotCompletedException;
import io.github.nitbravoa92.stockpilot.sale.Sale;
import io.github.nitbravoa92.stockpilot.sale.SaleRepository;
import io.github.nitbravoa92.stockpilot.sale.SaleStatus;
import io.github.nitbravoa92.stockpilot.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InvoiceService {

    private final InvoiceRepository invoices;
    private final InvoiceSequenceRepository sequences;
    private final SaleRepository sales;

    public InvoiceService(InvoiceRepository invoices, InvoiceSequenceRepository sequences, SaleRepository sales) {
        this.invoices = invoices;
        this.sequences = sequences;
        this.sales = sales;
    }

    @Transactional
    public InvoiceResponse createInvoice(long saleId) {
        long tenantId = TenantContext.requireTenantId();
        Sale sale = sales.findByIdAndTenantId(saleId, tenantId)
                .orElseThrow(() -> new NotFoundException("Sale not found"));
        if (sale.getStatus() != SaleStatus.COMPLETED) {
            throw new SaleNotCompletedException();
        }
        if (invoices.existsBySaleIdAndTenantId(saleId, tenantId)) {
            throw new ConflictException("Sale already has an invoice");
        }
        InvoiceSequence sequence = sequences.findByTenantIdForUpdate(tenantId)
                .orElseGet(() -> sequences.save(InvoiceSequence.startAtZero(tenantId)));
        String invoiceNumber = sale.getTenant().getTenantCode() + "-" + "%06d".formatted(sequence.allocateNext());
        Invoice invoice = invoices.save(new Invoice(sale.getTenant(), sale, invoiceNumber, sale.getTotalMinor()));
        return InvoiceResponse.from(invoice);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> listInvoices() {
        return invoices.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(InvoiceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(long invoiceId) {
        return InvoiceResponse.from(requireInvoice(invoiceId));
    }

    @Transactional(readOnly = true)
    public byte[] renderPdf(long invoiceId) {
        return requireInvoice(invoiceId).getPdf();
    }

    private Invoice requireInvoice(long invoiceId) {
        return invoices.findByIdAndTenantId(invoiceId, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Invoice not found"));
    }
}
