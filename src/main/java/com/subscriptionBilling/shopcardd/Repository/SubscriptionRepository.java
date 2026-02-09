package com.subscriptionBilling.shopcardd.Repository;

import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.Subscription;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    boolean existsByProjectAndPlanAndExternalUserIdAndStatus(
            Project project,
            Plan plan,
            String externalUserId,
            SubscriptionStatus status
    );


        Optional<Subscription> findByIdAndProject(Long id, Project project);

    Optional<Subscription> findByIdAndProjectId(Long id, Long projectId);


}
