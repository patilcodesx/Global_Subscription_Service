package com.subscriptionBilling.shopcardd.Dtos.request;

import lombok.Data;

@Data
public class PaymentCallbackRequest {

    private Long subscriptionId;
    private String paymentStatus; // SUCCESS / FAILED
    private String paymentId;
}
