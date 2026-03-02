package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.SubscriptionResponse;

public interface SubscriptionService {




    SubscriptionResponse createSubscription(CreateSubscriptionRequest request);

    void handlePaymentSuccess(Long subscriptionId ,Long projectId);

    void handlePaymentFailure(Long subscriptionId,  Long projectId,Integer attempt);

    SubscriptionResponse cancelSubscription(Long subscriptionId);
}
