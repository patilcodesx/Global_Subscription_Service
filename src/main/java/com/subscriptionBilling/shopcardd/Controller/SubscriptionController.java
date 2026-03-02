package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.SubscriptionResponse;
import com.subscriptionBilling.shopcardd.Service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private static final Logger log =
            LoggerFactory.getLogger(SubscriptionController.class);

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<SubscriptionResponse> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request
    ) {
        log.info("API request: Create Subscription, externalUserId={}, planId={}",
                request.getExternalUserId(), request.getPlanId());

        SubscriptionResponse response =
                subscriptionService.createSubscription(request);

        log.info("API response: Subscription created successfully, subscriptionId={}",
                response.getSubscriptionId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/{subscriptionId}/cancel")
    public ResponseEntity<SubscriptionResponse> cancelSubscription(
            @PathVariable Long subscriptionId
    ) {
        SubscriptionResponse response =
                subscriptionService.cancelSubscription(subscriptionId);

        return ResponseEntity.ok(response);
    }
}
