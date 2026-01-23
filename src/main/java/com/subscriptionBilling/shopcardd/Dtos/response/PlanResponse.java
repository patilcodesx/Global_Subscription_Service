package com.subscriptionBilling.shopcardd.Dtos.response;

import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class PlanResponse {

    private Long id;
    private String name;
    private BigDecimal price;
    private BillingCycle billingCycle;
    private Integer version;
    private String displayName;
    private String description;
    private java.util.List<PlanFeatureResponse> features;
}
