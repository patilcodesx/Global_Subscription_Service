package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import com.subscriptionBilling.shopcardd.tenant.RequestContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/test")
    public String testApiKey() {

        String tenantId = TenantContext.getTenantId();
        Long projectId = RequestContext.getProjectId();

        return "API KEY VALID ✅ | tenant=" + tenantId + " | projectId=" + projectId;
    }
}
