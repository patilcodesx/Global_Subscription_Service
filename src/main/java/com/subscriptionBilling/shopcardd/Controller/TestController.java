package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test/secure")
    public String securedTest() {

        // TenantContext se tenantId read kar rahe hain
        String tenantId = TenantContext.getTenantId();

        return "SECURE API HIT SUCCESSFULLY. Tenant = " + tenantId;
    }
}
