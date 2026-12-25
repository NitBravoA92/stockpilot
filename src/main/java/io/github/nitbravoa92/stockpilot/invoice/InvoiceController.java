package io.github.nitbravoa92.stockpilot.invoice;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
class InvoiceController {

    private final InvoiceService invoices;

    InvoiceController(InvoiceService invoices) {
        this.invoices = invoices;
    }

    @PostMapping("/sales/{saleId}/invoice")
    ResponseEntity<InvoiceResponse> createInvoice(@PathVariable long saleId) {
        InvoiceResponse created = invoices.createInvoice(saleId);
        return ResponseEntity.created(URI.create("/api/v1/invoices/" + created.id())).body(created);
    }

    @GetMapping("/invoices")
    List<InvoiceResponse> listInvoices() {
        return invoices.listInvoices();
    }

    @GetMapping("/invoices/{invoiceId}")
    InvoiceResponse getInvoice(@PathVariable long invoiceId) {
        return invoices.getInvoice(invoiceId);
    }

    @GetMapping(value = "/invoices/{invoiceId}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    ResponseEntity<byte[]> downloadPdf(@PathVariable long invoiceId) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .body(invoices.renderPdf(invoiceId));
    }
}
