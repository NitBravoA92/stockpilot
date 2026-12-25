package io.github.nitbravoa92.stockpilot.invoice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    @Query("select invoice from Invoice invoice where invoice.id = :id and invoice.tenant.id = :tenantId")
    Optional<Invoice> findByIdAndTenantId(@Param("id") Long id, @Param("tenantId") Long tenantId);

    @Query("""
            select case when count(invoice) > 0 then true else false end
            from Invoice invoice
            where invoice.sale.id = :saleId and invoice.tenant.id = :tenantId
            """)
    boolean existsBySaleIdAndTenantId(@Param("saleId") Long saleId, @Param("tenantId") Long tenantId);

    @Query("select invoice from Invoice invoice where invoice.tenant.id = :tenantId order by invoice.id desc")
    List<Invoice> findAllByTenantId(@Param("tenantId") Long tenantId);
}
