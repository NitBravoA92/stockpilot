package io.github.nitbravoa92.stockpilot.catalog;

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
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(nullable = false, length = 64)
    private String sku;

    @Column(name = "product_name", nullable = false, length = 160)
    private String productName;

    @Column(name = "unit_price_minor", nullable = false)
    private long unitPriceMinor;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    protected Product() {
    }

    public Product(Tenant tenant, String sku, String productName, long unitPriceMinor, boolean active) {
        this.tenant = tenant;
        this.sku = sku;
        this.productName = productName;
        this.unitPriceMinor = unitPriceMinor;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public long getUnitPriceMinor() {
        return unitPriceMinor;
    }

    public boolean isActive() {
        return active;
    }

    public void revise(String productName, long unitPriceMinor) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("productName is required");
        }
        if (unitPriceMinor < 0) {
            throw new IllegalArgumentException("unitPriceMinor cannot be negative");
        }
        this.productName = productName;
        this.unitPriceMinor = unitPriceMinor;
    }

    public void changeAvailability(boolean active) {
        this.active = active;
    }

    public String availabilityCode() {
        return active ? "ACTIVE" : "INACTIVE";
    }

    public String availabilityLabel() {
        return active ? "Active" : "Inactive";
    }

    public Tenant getTenant() {
        return tenant;
    }

    public boolean belongsTo(Tenant other) {
        if (other == null || tenant == null) {
            return false;
        }
        if (tenant == other) {
            return true;
        }
        Long tenantId = tenant.getId();
        return tenantId != null && tenantId.equals(other.getId());
    }
}
