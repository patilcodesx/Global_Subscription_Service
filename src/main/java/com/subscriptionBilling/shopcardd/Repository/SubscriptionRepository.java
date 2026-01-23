package com.subscriptionBilling.shopcardd.Repository;

import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.Subscription;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    // 🔹 Check if active subscription already exists
    boolean existsByProjectAndPlanAndCustomerIdAndStatusIn(
            Project project,
            Plan plan,
            Long customerId,
            List<SubscriptionStatus> statuses
    );


    // 🔹 Get active subscription for customer + plan
    Optional<Subscription> findByProjectAndPlanAndCustomerIdAndStatus(
            Project project,
            Plan plan,
            Long customerId,
            SubscriptionStatus status
    );

    // 🔹 Get all subscriptions of a customer
    List<Subscription> findByProjectAndCustomerId(
            Project project,
            Long customerId
    );
}
