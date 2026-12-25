package io.github.nitbravoa92.stockpilot.inventory;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StockItemRepository extends JpaRepository<StockItem, Long> {

    @Query("select stock from StockItem stock where stock.id = :id and stock.tenant.id = :tenantId")
    Optional<StockItem> findByIdAndTenantId(@Param("id") Long id, @Param("tenantId") Long tenantId);

    @Query("select stock from StockItem stock where stock.product.id = :productId and stock.tenant.id = :tenantId")
    Optional<StockItem> findByProductIdAndTenantId(@Param("productId") Long productId, @Param("tenantId") Long tenantId);

    @Query("select stock from StockItem stock where stock.tenant.id = :tenantId")
    List<StockItem> findAllByTenantId(@Param("tenantId") Long tenantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stock from StockItem stock where stock.product.id = :productId and stock.tenant.id = :tenantId")
    Optional<StockItem> findByProductIdAndTenantIdForUpdate(@Param("productId") Long productId, @Param("tenantId") Long tenantId);
}
