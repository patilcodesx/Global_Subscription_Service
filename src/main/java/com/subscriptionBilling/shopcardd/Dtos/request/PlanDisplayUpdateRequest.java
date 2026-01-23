package com.subscriptionBilling.shopcardd.Dtos.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class PlanDisplayUpdateRequest {

    @NotBlank(message = "Display name is required")
    private String displayName;

    private String description;
}
