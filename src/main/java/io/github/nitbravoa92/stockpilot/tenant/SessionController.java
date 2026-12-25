package io.github.nitbravoa92.stockpilot.tenant;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/session")
class SessionController {

    private final TenantService tenants;

    SessionController(TenantService tenants) {
        this.tenants = tenants;
    }

    @GetMapping
    SessionResponse current(Authentication authentication) {
        StockUser user = (StockUser) authentication.getPrincipal();
        String tenantLabel = tenants.findByTenantCode(user.getTenantCode())
                .map(Tenant::getDisplayName)
                .orElse(user.getTenantCode());
        return new SessionResponse(user.getUsername(), tenantLabel);
    }

    record SessionResponse(String username, String tenantLabel) {
    }
}
