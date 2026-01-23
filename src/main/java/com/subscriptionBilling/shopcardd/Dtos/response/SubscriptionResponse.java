package com.subscriptionBilling.shopcardd.Dtos.response;

import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class SubscriptionResponse {

    private Long id;

    private Long customerId;

    private Long planId;

    private SubscriptionStatus status;

    private LocalDateTime startDate;

    private LocalDateTime endDate;
}
