package com.subscriptionBilling.shopcardd.Dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSubscriptionRequest {

    @NotNull(message = "Plan id is required")
    private Long planId;

    @NotNull(message = "Customer id is required")
    private Long customerId;
}
