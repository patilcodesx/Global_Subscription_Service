package com.subscriptionBilling.shopcardd.Dtos.request;

import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePlanRequest {

    @NotBlank(message = "Plan name is required")
    private String name;

    @NotNull(message = "Billing cycle is required")
    private BillingCycle billingCycle;
}
