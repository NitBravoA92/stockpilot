package io.github.nitbravoa92.stockpilot.catalog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("select product from Product product where product.id = :id and product.tenant.id = :tenantId")
    Optional<Product> findByIdAndTenantId(@Param("id") Long id, @Param("tenantId") Long tenantId);

    @Query("select product from Product product where product.tenant.id = :tenantId order by product.sku")
    List<Product> findAllByTenantId(@Param("tenantId") Long tenantId);

    @Query("""
            select case when count(product) > 0 then true else false end
            from Product product
            where product.tenant.id = :tenantId and product.sku = :sku
            """)
    boolean existsByTenantIdAndSku(@Param("tenantId") Long tenantId, @Param("sku") String sku);
}
