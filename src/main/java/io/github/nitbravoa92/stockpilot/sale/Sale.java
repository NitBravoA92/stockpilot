package io.github.nitbravoa92.stockpilot.sale;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.error.InsufficientStockException;
import io.github.nitbravoa92.stockpilot.error.NotFoundException;
import io.github.nitbravoa92.stockpilot.error.ProductInactiveException;
import io.github.nitbravoa92.stockpilot.error.SaleNotDraftException;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "sale")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Enumerated(EnumType.STRING)
    @Column(name = "sale_status", nullable = false, length = 16)
    private SaleStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 16)
    private PaymentMethod paymentMethod;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleLine> lines = new ArrayList<>();

    protected Sale() {
    }

    private Sale(Tenant tenant) {
        this.tenant = tenant;
        this.status = SaleStatus.DRAFT;
    }

    public static Sale open(Tenant tenant) {
        return new Sale(tenant);
    }

    public Long getId() {
        return id;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public SaleStatus getStatus() {
        return status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public List<SaleLine> getLines() {
        return List.copyOf(lines);
    }

    public boolean isDraft() {
        return status == SaleStatus.DRAFT;
    }

    public long getTotalMinor() {
        long total = 0;
        for (SaleLine line : lines) {
            total = Math.addExact(total, Math.multiplyExact(line.getQuantity(), line.getUnitPriceMinor()));
        }
        return total;
    }

    public void addLine(Product product, int quantity) {
        if (!isDraft()) {
            throw new SaleNotDraftException();
        }
        if (product == null || !product.belongsTo(tenant)) {
            throw new NotFoundException("Product not found");
        }
        if (!product.isActive()) {
            throw new ProductInactiveException();
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        lines.add(new SaleLine(this, product, quantity, product.getUnitPriceMinor()));
    }

    public void completeSale(PaymentMethod paymentMethod, StockAdjuster stock) {
        if (!isDraft()) {
            throw new SaleNotDraftException();
        }
        if (paymentMethod == null) {
            throw new IllegalArgumentException("paymentMethod is required");
        }
        Map<Product, Integer> requested = quantitiesByProduct();
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            if (!stock.hasEnoughStock(entry.getKey(), entry.getValue())) {
                throw new InsufficientStockException();
            }
        }
        for (Map.Entry<Product, Integer> entry : requested.entrySet()) {
            stock.decreaseStock(entry.getKey(), entry.getValue());
        }
        this.paymentMethod = paymentMethod;
        this.status = SaleStatus.COMPLETED;
    }

    public void cancelDraft() {
        if (!isDraft()) {
            throw new SaleNotDraftException();
        }
        this.status = SaleStatus.CANCELLED;
    }

    private Map<Product, Integer> quantitiesByProduct() {
        Map<Product, Integer> requested = new LinkedHashMap<>();
        for (SaleLine line : lines) {
            requested.merge(line.getProduct(), line.getQuantity(), Integer::sum);
        }
        return requested;
    }
}
