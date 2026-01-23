package com.subscriptionBilling.shopcardd.Dtos.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PlanFeatureResponse {

    private String key;
    private String value;
}
