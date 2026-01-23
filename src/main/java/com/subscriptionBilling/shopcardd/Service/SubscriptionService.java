package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PaymentCallbackRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    // 🔹 Create new subscription
    SubscriptionResponse createSubscription(CreateSubscriptionRequest request);

    // 🔹 Cancel active subscription
    void cancelSubscription(Long subscriptionId);

    // 🔹 Get all subscriptions of a customer
    List<SubscriptionResponse> getSubscriptionsByCustomer(Long customerId);

    void handlePaymentCallback(PaymentCallbackRequest request);
}
