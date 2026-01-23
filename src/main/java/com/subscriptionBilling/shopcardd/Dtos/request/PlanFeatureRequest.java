package com.subscriptionBilling.shopcardd.Dtos.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlanFeatureRequest {

    @NotBlank(message = "Feature key is required")
    private String key;

    @NotBlank(message = "Feature value is required")
    private String value;
}
