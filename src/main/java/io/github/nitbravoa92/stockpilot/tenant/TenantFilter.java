package io.github.nitbravoa92.stockpilot.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class TenantFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Tenant-Id";

    private final TenantService tenants;

    public TenantFilter(TenantService tenants) {
        this.tenants = tenants;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/health")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-ui")
                || "/swagger-ui.html".equals(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof StockUser user)) {
            chain.doFilter(request, response);
            return;
        }
        String tenantCode = request.getHeader(HEADER);
        if (tenantCode == null || tenantCode.isBlank() || !tenantCode.equals(user.getTenantCode())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        Tenant tenant = tenants.findByTenantCode(tenantCode).orElse(null);
        if (tenant == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        TenantContext.setTenantId(tenant.getId());
        try {
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
