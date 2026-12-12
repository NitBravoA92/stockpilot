package io.github.nitbravoa92.stockpilot.inventory;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.catalog.ProductService;
import io.github.nitbravoa92.stockpilot.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockItemRepository stockItems;
    private final ProductService products;

    public StockService(StockItemRepository stockItems, ProductService products) {
        this.stockItems = stockItems;
        this.products = products;
    }

    @Transactional
    public StockReceiptResponse receiveStock(long productId, int quantityReceived) {
        long tenantId = TenantContext.requireTenantId();
        Product product = products.requireProduct(productId);
        StockItem stock = stockItems.findByProductIdAndTenantId(productId, tenantId)
                .orElseGet(() -> stockItems.save(StockItem.open(product.getTenant(), product)));
        stock.receiveStock(quantityReceived);
        return StockReceiptResponse.from(stock);
    }
}
