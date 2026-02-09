package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.SubscriptionResponse;
import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.PlanVersion;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.Subscription;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import com.subscriptionBilling.shopcardd.Repository.PlanRepository;
import com.subscriptionBilling.shopcardd.Repository.PlanVersionRepository;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.Repository.SubscriptionRepository;
import com.subscriptionBilling.shopcardd.messaging.dto.PaymentRequestEvent;
import com.subscriptionBilling.shopcardd.messaging.producer.PaymentEventPublisher;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final ProjectRepository projectRepository;
    private final PaymentEventPublisher paymentEventPublisher;

    // =====================================================
    // CREATE SUBSCRIPTION
    // =====================================================
    @Override
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request) {

        Project project = getCurrentProject();

        // 1️⃣ Validate plan
        Plan plan = planRepository.findByIdAndProject(request.getPlanId(), project)
                .orElseThrow(() -> new IllegalStateException("PLAN_NOT_FOUND"));

        if (!Boolean.TRUE.equals(plan.getActive())) {
            throw new IllegalStateException("PLAN_INACTIVE");
        }

        // 2️⃣ Block duplicate ACTIVE subscription
        boolean alreadyActive =
                subscriptionRepository.existsByProjectAndPlanAndExternalUserIdAndStatus(
                        project,
                        plan,
                        request.getExternalUserId(),
                        SubscriptionStatus.ACTIVE
                );

        if (alreadyActive) {
            throw new IllegalStateException("SUBSCRIPTION_ALREADY_ACTIVE");
        }

        // 3️⃣ Get current plan version
        PlanVersion currentVersion =
                planVersionRepository.findByPlanAndIsCurrentTrue(plan)
                        .orElseThrow(() -> new IllegalStateException("PLAN_VERSION_MISSING"));

        // 4️⃣ Create subscription in PENDING
        Subscription subscription = new Subscription();
        subscription.setProject(project);
        subscription.setPlan(plan);
        subscription.setPlanVersion(currentVersion);
        subscription.setExternalUserId(request.getExternalUserId());
        subscription.setStatus(SubscriptionStatus.PENDING);
        subscription.setRetryCount(0);

        Subscription saved = subscriptionRepository.save(subscription);

        // 5️⃣ Publish PAYMENT REQUEST event (RabbitMQ)
        PaymentRequestEvent event = new PaymentRequestEvent();
        event.setSubscriptionId(saved.getId());
        event.setProjectId(project.getId());
        event.setPlanId(plan.getId());
        event.setExternalUserId(request.getExternalUserId());
        event.setAmount(currentVersion.getPrice());
        event.setIdempotencyKey("sub_" + saved.getId());

        paymentEventPublisher.publishPaymentRequest(event);

        // 6️⃣ API Response
        return SubscriptionResponse.builder()
                .subscriptionId(saved.getId())
                .status(saved.getStatus())
                .planId(plan.getId())
                .planVersion(currentVersion.getVersion())
                .price(currentVersion.getPrice())
                .billingCycle(currentVersion.getBillingCycle())
                .build();
    }

    // =====================================================
    // PAYMENT SUCCESS HANDLER
    // =====================================================
    @Override
    public void handlePaymentSuccess(Long subscriptionId ,Long projectId) {

        Project project = getCurrentProject();

        Subscription subscription =
                subscriptionRepository.findByIdAndProject(subscriptionId, project)
                        .orElseThrow(() -> new IllegalStateException("SUBSCRIPTION_NOT_FOUND"));

        // 🔁 Idempotency guard
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE ||
                subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            return;
        }

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartedAt(LocalDateTime.now());
        subscription.setRetryCount(0);
        subscription.setSuspendedAt(null);

        subscriptionRepository.save(subscription);
    }

    // =====================================================
    // PAYMENT FAILURE HANDLER
    // =====================================================
    @Override
    public void handlePaymentFailure(Long subscriptionId,  Long projectId,Integer attempt) {

        Project project = getCurrentProject();

        Subscription subscription =
                subscriptionRepository.findByIdAndProject(subscriptionId, project)
                        .orElseThrow(() -> new IllegalStateException("SUBSCRIPTION_NOT_FOUND"));

        // Already cancelled → ignore
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            return;
        }

        subscription.setRetryCount(attempt);

        if (attempt < 3) {
            // Grace period
            subscription.setStatus(SubscriptionStatus.SUSPENDED);
            subscription.setSuspendedAt(LocalDateTime.now());
        } else {
            // Final failure
            subscription.setStatus(SubscriptionStatus.CANCELLED);
            subscription.setCancelledAt(LocalDateTime.now());
        }

        subscriptionRepository.save(subscription);
    }

    // =====================================================
    // HELPER
    // =====================================================
    private Project getCurrentProject() {
        String tenantId = TenantContext.getTenantId();
        return projectRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalStateException("INVALID_TENANT"));
    }
}
