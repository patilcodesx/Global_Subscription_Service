package com.subscriptionBilling.shopcardd.messaging.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequestEvent {

    private String idempotencyKey;

    private Long subscriptionId;
    private Long projectId;
    private Long planId;
    private String externalUserId;

    private BigDecimal amount;
}
