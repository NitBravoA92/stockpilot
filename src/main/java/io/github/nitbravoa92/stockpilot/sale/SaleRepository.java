package io.github.nitbravoa92.stockpilot.sale;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query("select sale from Sale sale where sale.id = :id and sale.tenant.id = :tenantId")
    Optional<Sale> findByIdAndTenantId(@Param("id") Long id, @Param("tenantId") Long tenantId);

    @Query("select sale from Sale sale where sale.tenant.id = :tenantId order by sale.id desc")
    List<Sale> findAllByTenantId(@Param("tenantId") Long tenantId);
}
