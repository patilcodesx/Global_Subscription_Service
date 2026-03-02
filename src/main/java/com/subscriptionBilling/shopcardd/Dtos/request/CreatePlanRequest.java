package com.subscriptionBilling.shopcardd.Dtos.request;

import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class CreatePlanRequest {

    @NotBlank(message = "Plan name is required")
    private String name;

    @NotBlank(message = "Display name is required")
    private String displayName;

    private String description;

    @NotNull(message = "Price is required")
    @PositiveOrZero(message = "Price cannot be negative")
    private BigDecimal price;

    @NotNull(message = "Duration is required")
    @jakarta.validation.constraints.Min(value = 1, message = "Minimum 1 day required")
    @jakarta.validation.constraints.Max(value = 3650, message = "Duration too large")
    private Integer durationInDays;

    @NotNull
    private Boolean freeTrial;

    @NotEmpty(message = "At least one feature is required")
    private List<@Valid PlanFeatureRequest> features;
}
