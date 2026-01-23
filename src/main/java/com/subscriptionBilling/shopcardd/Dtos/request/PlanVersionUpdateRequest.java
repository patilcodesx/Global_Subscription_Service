package com.subscriptionBilling.shopcardd.Dtos.request;

import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class PlanVersionUpdateRequest {

    @NotNull
    @PositiveOrZero
    private BigDecimal price;

    @NotNull
    private BillingCycle billingCycle;

    @NotEmpty
    private List<PlanFeatureRequest> features;
}
