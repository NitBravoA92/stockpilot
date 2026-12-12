package io.github.nitbravoa92.stockpilot.tenant;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class TenantDataInitializer implements ApplicationRunner {

    private final TenantService tenants;

    public TenantDataInitializer(TenantService tenants) {
        this.tenants = tenants;
    }

    @Override
    public void run(ApplicationArguments args) {
        tenants.ensureTenant("NORTH", "North");
        tenants.ensureTenant("SOUTH", "South");
    }
}
