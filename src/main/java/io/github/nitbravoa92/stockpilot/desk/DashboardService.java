package io.github.nitbravoa92.stockpilot.desk;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.catalog.ProductRepository;
import io.github.nitbravoa92.stockpilot.inventory.StockItem;
import io.github.nitbravoa92.stockpilot.inventory.StockItemRepository;
import io.github.nitbravoa92.stockpilot.invoice.InvoiceRepository;
import io.github.nitbravoa92.stockpilot.sale.Sale;
import io.github.nitbravoa92.stockpilot.sale.SaleRepository;
import io.github.nitbravoa92.stockpilot.sale.SaleStatus;
import io.github.nitbravoa92.stockpilot.shared.CountBucket;
import io.github.nitbravoa92.stockpilot.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class DashboardService {

    private final SaleRepository sales;
    private final ProductRepository products;
    private final StockItemRepository stockItems;
    private final InvoiceRepository invoices;

    public DashboardService(SaleRepository sales, ProductRepository products, StockItemRepository stockItems,
                            InvoiceRepository invoices) {
        this.sales = sales;
        this.products = products;
        this.stockItems = stockItems;
        this.invoices = invoices;
    }

    @Transactional(readOnly = true)
    public CounterSummary summarize() {
        long tenantId = TenantContext.requireTenantId();
        List<Sale> tenantSales = sales.findAllByTenantId(tenantId);
        List<Product> catalog = products.findAllByTenantId(tenantId);
        List<StockItem> levels = stockItems.findAllByTenantId(tenantId);
        long completedTotal = tenantSales.stream()
                .filter(sale -> sale.getStatus() == SaleStatus.COMPLETED)
                .mapToLong(Sale::getTotalMinor)
                .sum();
        return new CounterSummary(
                salesByStatus(tenantSales),
                completedTotal,
                stockOnHand(catalog, levels),
                invoices.findAllByTenantId(tenantId).size());
    }

    private List<CountBucket> salesByStatus(List<Sale> tenantSales) {
        return Arrays.stream(SaleStatus.values())
                .map(status -> new CountBucket(status.name(), status.label(),
                        tenantSales.stream().filter(sale -> sale.getStatus() == status).count()))
                .toList();
    }

    private List<CountBucket> stockOnHand(List<Product> catalog, List<StockItem> levels) {
        return catalog.stream()
                .map(product -> new CountBucket(
                        product.getSku(),
                        product.getProductName(),
                        levels.stream()
                                .filter(stock -> stock.getProduct().getId().equals(product.getId()))
                                .mapToLong(StockItem::getQuantityOnHand)
                                .findFirst()
                                .orElse(0)))
                .toList();
    }
}
