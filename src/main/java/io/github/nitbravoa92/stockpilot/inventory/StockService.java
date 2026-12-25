package io.github.nitbravoa92.stockpilot.inventory;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.catalog.ProductService;
import io.github.nitbravoa92.stockpilot.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StockService {

    private final StockItemRepository stockItems;
    private final ProductService products;

    public StockService(StockItemRepository stockItems, ProductService products) {
        this.stockItems = stockItems;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<StockLevelResponse> listLevels() {
        long tenantId = TenantContext.requireTenantId();
        return products.listProducts().stream()
                .map(product -> StockLevelResponse.from(
                        requireLoaded(product.id()),
                        stockItems.findByProductIdAndTenantId(product.id(), tenantId)
                                .map(StockItem::getQuantityOnHand)
                                .orElse(0)))
                .toList();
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

    private Product requireLoaded(long productId) {
        return products.requireProduct(productId);
    }
}
