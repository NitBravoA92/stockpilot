package io.github.nitbravoa92.stockpilot.tenant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TenantService {

    private final TenantRepository tenants;

    public TenantService(TenantRepository tenants) {
        this.tenants = tenants;
    }

    @Transactional(readOnly = true)
    public Optional<Tenant> findByTenantCode(String tenantCode) {
        return tenants.findByTenantCode(tenantCode);
    }

    @Transactional
    public Tenant ensureTenant(String tenantCode, String displayName) {
        return tenants.findByTenantCode(tenantCode)
                .orElseGet(() -> tenants.save(new Tenant(tenantCode, displayName)));
    }
}
