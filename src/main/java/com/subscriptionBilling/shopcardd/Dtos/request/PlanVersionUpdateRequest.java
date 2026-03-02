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
    @jakarta.validation.constraints.Min(value = 1, message = "Minimum 1 day required")
    @jakarta.validation.constraints.Max(value = 3650, message = "Duration too large")
    private Integer durationInDays;

    @NotEmpty
    private List<PlanFeatureRequest> features;

    @NotNull
    public Boolean freeTrial;

}
