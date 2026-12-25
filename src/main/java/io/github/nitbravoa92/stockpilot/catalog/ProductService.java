package io.github.nitbravoa92.stockpilot.catalog;

import io.github.nitbravoa92.stockpilot.error.ConflictException;
import io.github.nitbravoa92.stockpilot.error.NotFoundException;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import io.github.nitbravoa92.stockpilot.tenant.TenantContext;
import io.github.nitbravoa92.stockpilot.tenant.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository products;
    private final TenantRepository tenants;

    public ProductService(ProductRepository products, TenantRepository tenants) {
        this.products = products;
        this.tenants = tenants;
    }

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        long tenantId = TenantContext.requireTenantId();
        if (products.existsByTenantIdAndSku(tenantId, request.sku())) {
            throw new ConflictException("Sku already exists for this tenant");
        }
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new NotFoundException("Tenant not found"));
        Product product = products.save(new Product(
                tenant,
                request.sku(),
                request.productName(),
                request.unitPriceMinor(),
                request.isActive()));
        return ProductResponse.from(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listProducts() {
        return products.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(long productId) {
        return ProductResponse.from(requireProduct(productId));
    }

    @Transactional
    public ProductResponse reviseProduct(long productId, ReviseProductRequest request) {
        Product product = requireProduct(productId);
        product.revise(request.productName(), request.unitPriceMinor());
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse changeAvailability(long productId, boolean active) {
        Product product = requireProduct(productId);
        product.changeAvailability(active);
        return ProductResponse.from(product);
    }

    @Transactional(readOnly = true)
    public Product requireProduct(long productId) {
        return products.findByIdAndTenantId(productId, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }
}
