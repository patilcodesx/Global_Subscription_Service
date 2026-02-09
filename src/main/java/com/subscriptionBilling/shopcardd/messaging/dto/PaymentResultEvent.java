package com.subscriptionBilling.shopcardd.messaging.dto;

import lombok.Data;

@Data
public class PaymentResultEvent {

    private Long paymentId;
    private String idempotencyKey;

    private Long subscriptionId;
    private Long projectId;

    private PaymentStatus status; // SUCCESS | FAILED
    private Integer attempt;
}
