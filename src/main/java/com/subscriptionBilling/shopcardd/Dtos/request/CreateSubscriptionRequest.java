package com.subscriptionBilling.shopcardd.Dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSubscriptionRequest {

    @NotNull(message = "planId is required")
    private Long planId;

    @NotBlank(message = "externalUserId is required")
    private String externalUserId;
}
