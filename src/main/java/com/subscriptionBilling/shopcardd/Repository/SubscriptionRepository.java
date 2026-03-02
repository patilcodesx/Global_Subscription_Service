package com.subscriptionBilling.shopcardd.Repository;

import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.Subscription;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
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

    @Modifying
    @Query("""
    update Subscription s
    set s.status = com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus.EXPIRED
    where s.status = com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus.ACTIVE
    and s.expiresAt <= :now
""")
    int expireActiveSubscriptions(@Param("now") LocalDateTime now);

    boolean existsByProjectAndPlanAndExternalUserIdAndPlanVersion_FreeTrialTrue(
            Project project,
            Plan plan,
            String externalUserId
    );


}
