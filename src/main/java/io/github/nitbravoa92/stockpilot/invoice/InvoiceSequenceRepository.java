package io.github.nitbravoa92.stockpilot.invoice;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InvoiceSequenceRepository extends JpaRepository<InvoiceSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select sequence from InvoiceSequence sequence where sequence.tenantId = :tenantId")
    Optional<InvoiceSequence> findByTenantIdForUpdate(@Param("tenantId") Long tenantId);
}
