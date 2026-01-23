package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.PaymentCallbackRequest;
import com.subscriptionBilling.shopcardd.Service.SubscriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public class PaymentCallbackController {

    private SubscriptionService subscriptionService;

    @PostMapping("/payment/callback")
    public ResponseEntity<Void> handlePaymentCallback(
            @RequestBody PaymentCallbackRequest request) {

        subscriptionService.handlePaymentCallback(request);
        return ResponseEntity.ok().build();
    }

}
