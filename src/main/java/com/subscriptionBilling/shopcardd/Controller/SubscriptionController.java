package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.SubscriptionResponse;
import com.subscriptionBilling.shopcardd.Service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    // 🔹 CREATE SUBSCRIPTION
    @PostMapping
    public ResponseEntity<SubscriptionResponse> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request
    ) {
        SubscriptionResponse response =
                subscriptionService.createSubscription(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 🔹 CANCEL SUBSCRIPTION
    @PostMapping("/{subscriptionId}/cancel")
    public ResponseEntity<Void> cancelSubscription(
            @PathVariable Long subscriptionId
    ) {
        subscriptionService.cancelSubscription(subscriptionId);
        return ResponseEntity.noContent().build();
    }

    // 🔹 GET CUSTOMER SUBSCRIPTIONS
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<SubscriptionResponse>> getSubscriptionsByCustomer(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                subscriptionService.getSubscriptionsByCustomer(customerId)
        );
    }
}
