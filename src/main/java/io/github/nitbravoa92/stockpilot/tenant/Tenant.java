package io.github.nitbravoa92.stockpilot.tenant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tenant")
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_code", nullable = false, unique = true, length = 32)
    private String tenantCode;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    protected Tenant() {
    }

    public Tenant(String tenantCode, String displayName) {
        this.tenantCode = tenantCode;
        this.displayName = displayName;
    }

    public Long getId() {
        return id;
    }

    public String getTenantCode() {
        return tenantCode;
    }

    public String getDisplayName() {
        return displayName;
    }
}
