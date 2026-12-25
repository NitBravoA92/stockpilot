package io.github.nitbravoa92.stockpilot.invoice;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import io.github.nitbravoa92.stockpilot.sale.Sale;
import io.github.nitbravoa92.stockpilot.sale.SaleLine;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.io.ByteArrayOutputStream;

@Entity
@Table(name = "invoice")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false, unique = true)
    private Sale sale;

    @Column(name = "invoice_number", nullable = false, length = 32)
    private String invoiceNumber;

    @Column(name = "total_minor", nullable = false)
    private long totalMinor;

    protected Invoice() {
    }

    public Invoice(Tenant tenant, Sale sale, String invoiceNumber, long totalMinor) {
        this.tenant = tenant;
        this.sale = sale;
        this.invoiceNumber = invoiceNumber;
        this.totalMinor = totalMinor;
    }

    public Long getId() {
        return id;
    }

    public Sale getSale() {
        return sale;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public long getTotalMinor() {
        return totalMinor;
    }

    public byte[] getPdf() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, output);
            document.open();
            document.add(new Paragraph("Invoice " + invoiceNumber));
            document.add(new Paragraph("Tenant " + tenant.getTenantCode() + " " + tenant.getDisplayName()));
            for (SaleLine line : sale.getLines()) {
                document.add(new Paragraph(line.getQuantity() + " " + line.getProductName() + " " + line.getUnitPriceMinor()));
            }
            document.add(new Paragraph("Total " + totalMinor));
        } catch (DocumentException exception) {
            throw new IllegalStateException("Could not render invoice pdf", exception);
        } finally {
            document.close();
        }
        return output.toByteArray();
    }
}
