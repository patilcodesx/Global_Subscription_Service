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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private static final Logger log =
            LoggerFactory.getLogger(SubscriptionServiceImpl.class);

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

        log.info("Creating subscription for externalUserId={}, planId={}",
                request.getExternalUserId(), request.getPlanId());

        Project project = getCurrentProject();

        Plan plan = planRepository.findByIdAndProject(request.getPlanId(), project)
                .orElseThrow(() -> {
                    log.error("Plan not found. planId={}", request.getPlanId());
                    return new IllegalStateException("PLAN_NOT_FOUND");
                });

        if (!Boolean.TRUE.equals(plan.getActive())) {
            log.warn("Inactive plan used for subscription. planId={}", plan.getId());
            throw new IllegalStateException("PLAN_INACTIVE");
        }

        boolean alreadyActive =
                subscriptionRepository.existsByProjectAndPlanAndExternalUserIdAndStatus(
                        project,
                        plan,
                        request.getExternalUserId(),
                        SubscriptionStatus.ACTIVE
                );




        if (alreadyActive) {
            log.warn("Duplicate active subscription blocked. externalUserId={}, planId={}",
                    request.getExternalUserId(), plan.getId());
            throw new IllegalStateException("SUBSCRIPTION_ALREADY_ACTIVE");
        }

        PlanVersion currentVersion =
                planVersionRepository.findByPlanAndIsCurrentTrue(plan)
                        .orElseThrow(() -> {
                            log.error("Current plan version missing. planId={}", plan.getId());
                            return new IllegalStateException("PLAN_VERSION_MISSING");
                        });

        if (Boolean.TRUE.equals(currentVersion.getFreeTrial())) {

            boolean alreadyUsedTrial =
                    subscriptionRepository.existsByProjectAndPlanAndExternalUserIdAndPlanVersion_FreeTrialTrue(
                            project,
                            plan,
                            request.getExternalUserId()
                    );

            if (alreadyUsedTrial) {
                throw new IllegalStateException("FREE_TRIAL_ALREADY_USED");
            }
        }

        Subscription subscription = new Subscription();
        subscription.setProject(project);
        subscription.setPlan(plan);
        subscription.setPlanVersion(currentVersion);
        subscription.setExternalUserId(request.getExternalUserId());
        subscription.setStatus(SubscriptionStatus.PENDING);
        subscription.setRetryCount(0);

        Subscription saved = subscriptionRepository.save(subscription);

        if (Boolean.TRUE.equals(currentVersion.getFreeTrial())) {

            LocalDateTime start = LocalDateTime.now();

            saved.setStatus(SubscriptionStatus.ACTIVE);
            saved.setStartedAt(start);
            saved.setExpiresAt(start.plusDays(currentVersion.getDurationInDays()));

            subscriptionRepository.save(saved);

            log.info("Free trial activated directly. subscriptionId={}", saved.getId());

        } else {

            PaymentRequestEvent event = new PaymentRequestEvent();
            event.setSubscriptionId(saved.getId());
            event.setProjectId(project.getId());
            event.setPlanId(plan.getId());
            event.setExternalUserId(request.getExternalUserId());
            event.setAmount(currentVersion.getPrice());
            event.setIdempotencyKey("sub_" + saved.getId());

            paymentEventPublisher.publishPaymentRequest(event);

            log.info("Payment request event published. subscriptionId={}", saved.getId());
        }

        return SubscriptionResponse.builder()
                .subscriptionId(saved.getId())
                .status(saved.getStatus())
                .planId(plan.getId())
                .planVersion(currentVersion.getVersion())
                .price(currentVersion.getPrice())
                .durationInDays(currentVersion.getDurationInDays())
                .build();
    }

    // =====================================================
    // PAYMENT SUCCESS HANDLER
    // =====================================================
    @Override
    public void handlePaymentSuccess(Long subscriptionId, Long projectId) {

        log.info("Handling payment success. subscriptionId={}", subscriptionId);

        Project project = getCurrentProject();

        Subscription subscription =
                subscriptionRepository.findByIdAndProject(subscriptionId, project)
                        .orElseThrow(() -> {
                            log.error("Subscription not found on payment success. subscriptionId={}",
                                    subscriptionId);
                            return new IllegalStateException("SUBSCRIPTION_NOT_FOUND");
                        });

        if (subscription.getStatus() == SubscriptionStatus.ACTIVE ||
                subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            log.debug("Idempotent payment success ignored. subscriptionId={}, status={}",
                    subscriptionId, subscription.getStatus());
            return;
        }

        LocalDateTime start = LocalDateTime.now();

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartedAt(start);
        subscription.setRetryCount(0);
        subscription.setSuspendedAt(null);

// 🔥 Expiry calculation
        Integer duration = subscription.getPlanVersion().getDurationInDays();
        subscription.setExpiresAt(start.plusDays(duration));

        subscriptionRepository.save(subscription);
        log.info("Subscription activated successfully. subscriptionId={}", subscriptionId);
    }

    // =====================================================
    // PAYMENT FAILURE HANDLER
    // =====================================================
    @Override
    public void handlePaymentFailure(Long subscriptionId, Long projectId, Integer attempt) {

        log.warn("Handling payment failure. subscriptionId={}, attempt={}",
                subscriptionId, attempt);

        Project project = getCurrentProject();

        Subscription subscription =
                subscriptionRepository.findByIdAndProject(subscriptionId, project)
                        .orElseThrow(() -> {
                            log.error("Subscription not found on payment failure. subscriptionId={}",
                                    subscriptionId);
                            return new IllegalStateException("SUBSCRIPTION_NOT_FOUND");
                        });

        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            log.debug("Payment failure ignored. Subscription already cancelled. subscriptionId={}",
                    subscriptionId);
            return;
        }

        subscription.setRetryCount(attempt);

        if (attempt < 3) {
            subscription.setStatus(SubscriptionStatus.SUSPENDED);
            subscription.setSuspendedAt(LocalDateTime.now());
            log.info("Subscription suspended. subscriptionId={}, retryCount={}",
                    subscriptionId, attempt);
        } else {
            subscription.setStatus(SubscriptionStatus.CANCELLED);
            subscription.setCancelledAt(LocalDateTime.now());
            log.error("Subscription cancelled after retries exhausted. subscriptionId={}",
                    subscriptionId);
        }

        subscriptionRepository.save(subscription);
    }

    @Override
    public SubscriptionResponse cancelSubscription(Long subscriptionId) {

        Project project = getCurrentProject();

        Subscription subscription =
                subscriptionRepository.findByIdAndProject(subscriptionId, project)
                        .orElseThrow(() ->
                                new IllegalStateException("SUBSCRIPTION_NOT_FOUND"));

        // Idempotent handling
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED
                || subscription.getStatus() == SubscriptionStatus.EXPIRED) {

            return buildResponse(subscription);
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());

        subscriptionRepository.save(subscription);

        return buildResponse(subscription);
    }

    // =====================================================
    // HELPER
    // =====================================================
    private Project getCurrentProject() {
        String tenantId = TenantContext.getTenantId();
        return projectRepository.findByTenantId(tenantId)
                .orElseThrow(() -> {
                    log.error("Invalid tenant. tenantId={}", tenantId);
                    return new IllegalStateException("INVALID_TENANT");
                });
    }

    private SubscriptionResponse buildResponse(Subscription subscription) {

        PlanVersion version = subscription.getPlanVersion();

        return SubscriptionResponse.builder()
                .subscriptionId(subscription.getId())
                .status(subscription.getStatus())
                .planId(subscription.getPlan().getId())
                .planVersion(version.getVersion())
                .price(version.getPrice())
                .durationInDays(version.getDurationInDays())
                .build();
    }
}
