package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.catalog.ProductService;
import io.github.nitbravoa92.stockpilot.error.NotFoundException;
import io.github.nitbravoa92.stockpilot.inventory.StockItem;
import io.github.nitbravoa92.stockpilot.inventory.StockItemRepository;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import io.github.nitbravoa92.stockpilot.tenant.TenantContext;
import io.github.nitbravoa92.stockpilot.tenant.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class SaleService {

    private final SaleRepository sales;
    private final ProductService products;
    private final StockItemRepository stockItems;
    private final TenantRepository tenants;

    public SaleService(SaleRepository sales, ProductService products, StockItemRepository stockItems,
                       TenantRepository tenants) {
        this.sales = sales;
        this.products = products;
        this.stockItems = stockItems;
        this.tenants = tenants;
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> listSales() {
        return sales.findAllByTenantId(TenantContext.requireTenantId()).stream()
                .map(SaleResponse::from)
                .toList();
    }

    @Transactional
    public SaleResponse openSale() {
        long tenantId = TenantContext.requireTenantId();
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new NotFoundException("Tenant not found"));
        return SaleResponse.from(sales.save(Sale.open(tenant)));
    }

    @Transactional
    public SaleResponse addLine(long saleId, long productId, int quantity) {
        Sale sale = requireSale(saleId);
        Product product = products.requireProduct(productId);
        sale.addLine(product, quantity);
        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse completeSale(long saleId, PaymentMethod paymentMethod) {
        Sale sale = requireSale(saleId);
        long tenantId = TenantContext.requireTenantId();
        Map<Long, StockItem> locked = new LinkedHashMap<>();
        for (SaleLine line : sale.getLines()) {
            long productId = line.getProductId();
            if (!locked.containsKey(productId)) {
                stockItems.findByProductIdAndTenantIdForUpdate(productId, tenantId)
                        .ifPresent(item -> locked.put(productId, item));
            }
        }
        sale.completeSale(paymentMethod, new LockedStock(locked));
        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse cancelDraft(long saleId) {
        Sale sale = requireSale(saleId);
        sale.cancelDraft();
        return SaleResponse.from(sale);
    }

    private Sale requireSale(long saleId) {
        return sales.findByIdAndTenantId(saleId, TenantContext.requireTenantId())
                .orElseThrow(() -> new NotFoundException("Sale not found"));
    }
}
