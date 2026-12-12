package io.github.nitbravoa92.stockpilot.invoice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "invoice_sequence")
public class InvoiceSequence {

    @Id
    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "issued_count", nullable = false)
    private long issuedCount;

    protected InvoiceSequence() {
    }

    private InvoiceSequence(Long tenantId, long issuedCount) {
        this.tenantId = tenantId;
        this.issuedCount = issuedCount;
    }

    public static InvoiceSequence startAtZero(Long tenantId) {
        return new InvoiceSequence(tenantId, 0L);
    }

    public long allocateNext() {
        issuedCount = issuedCount + 1;
        return issuedCount;
    }
}
