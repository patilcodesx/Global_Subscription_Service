package com.subscriptionBilling.shopcardd.Dtos.response;

import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class SubscriptionResponse {

    private Long subscriptionId;
    private SubscriptionStatus status;

    private Long planId;
    private Integer planVersion;

    private BigDecimal price;
    private BillingCycle billingCycle;
}
