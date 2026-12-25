package io.github.nitbravoa92.stockpilot.inventory;

import io.github.nitbravoa92.stockpilot.catalog.Product;
import io.github.nitbravoa92.stockpilot.error.InsufficientStockException;
import io.github.nitbravoa92.stockpilot.tenant.Tenant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_item")
public class StockItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity_on_hand", nullable = false)
    private int quantityOnHand;

    protected StockItem() {
    }

    public StockItem(Tenant tenant, Product product, int quantityOnHand) {
        if (quantityOnHand < 0) {
            throw new IllegalArgumentException("quantity cannot be negative");
        }
        if (product == null || !product.belongsTo(tenant)) {
            throw new IllegalArgumentException("product belongs to another tenant");
        }
        this.tenant = tenant;
        this.product = product;
        this.quantityOnHand = quantityOnHand;
    }

    public static StockItem open(Tenant tenant, Product product) {
        return new StockItem(tenant, product, 0);
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public void receiveStock(int quantity) {
        increaseStock(quantity);
    }

    public boolean hasEnoughStock(int requestedQuantity) {
        return requestedQuantity >= 0 && quantityOnHand >= requestedQuantity;
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        if (!hasEnoughStock(quantity)) {
            throw new InsufficientStockException();
        }
        quantityOnHand -= quantity;
    }

    public void increaseStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        quantityOnHand += quantity;
    }
}
