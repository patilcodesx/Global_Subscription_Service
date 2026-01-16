package com.subscriptionBilling.shopcardd.Dtos.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PlanListResponse {
    private List<PlanResponse> plans;
}
