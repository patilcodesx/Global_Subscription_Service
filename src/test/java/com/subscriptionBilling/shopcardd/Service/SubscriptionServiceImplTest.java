package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Model.core.*;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import com.subscriptionBilling.shopcardd.Repository.*;
import com.subscriptionBilling.shopcardd.messaging.producer.PaymentEventPublisher;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceImplTest {

    @Mock SubscriptionRepository subscriptionRepository;
    @Mock PlanRepository planRepository;
    @Mock PlanVersionRepository planVersionRepository;
    @Mock ProjectRepository projectRepository;
    @Mock PaymentEventPublisher paymentEventPublisher;

    @InjectMocks SubscriptionServiceImpl service;

    // ===================== HELPERS =====================

    private Project project() {
        Project p = new Project();
        p.setId(1L);
        p.setTenantId("tenant1");
        return p;
    }

    private Plan activePlan() {
        Plan p = new Plan();
        p.setId(10L);
        p.setActive(true);
        return p;
    }

    private Plan inactivePlan() {
        Plan p = new Plan();
        p.setId(10L);
        p.setActive(false);
        return p;
    }

    private PlanVersion version(boolean freeTrial) {
        PlanVersion v = new PlanVersion();
        v.setVersion(1);
        v.setPrice(BigDecimal.valueOf(100));
        v.setDurationInDays(30);
        v.setFreeTrial(freeTrial);
        return v;
    }

    private CreateSubscriptionRequest request() {
        CreateSubscriptionRequest r = new CreateSubscriptionRequest();
        r.setPlanId(10L);
        r.setExternalUserId("user1");
        return r;
    }

    // =========================================================
    // CREATE SUBSCRIPTION - ALL BRANCHES
    // =========================================================

    @Test
    void createSubscription_planNotFound() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));

            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalStateException.class,
                    () -> service.createSubscription(request()));
        }
    }

    @Test
    void createSubscription_planInactive() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));

            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(inactivePlan()));

            assertThrows(IllegalStateException.class,
                    () -> service.createSubscription(request()));
        }
    }

    @Test
    void createSubscription_duplicateActive() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));

            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(activePlan()));

            when(subscriptionRepository
                    .existsByProjectAndPlanAndExternalUserIdAndStatus(
                            any(), any(), any(), any()))
                    .thenReturn(true);

            assertThrows(IllegalStateException.class,
                    () -> service.createSubscription(request()));
        }
    }

    @Test
    void createSubscription_versionMissing() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));

            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(activePlan()));

            when(subscriptionRepository
                    .existsByProjectAndPlanAndExternalUserIdAndStatus(
                            any(), any(), any(), any()))
                    .thenReturn(false);

            when(planVersionRepository.findByPlanAndIsCurrentTrue(any()))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalStateException.class,
                    () -> service.createSubscription(request()));
        }
    }

    @Test
    void createSubscription_freeTrialAlreadyUsed() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));

            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(activePlan()));

            when(subscriptionRepository
                    .existsByProjectAndPlanAndExternalUserIdAndStatus(
                            any(), any(), any(), any()))
                    .thenReturn(false);

            when(planVersionRepository.findByPlanAndIsCurrentTrue(any()))
                    .thenReturn(Optional.of(version(true)));

            when(subscriptionRepository
                    .existsByProjectAndPlanAndExternalUserIdAndPlanVersion_FreeTrialTrue(
                            any(), any(), any()))
                    .thenReturn(true);

            assertThrows(IllegalStateException.class,
                    () -> service.createSubscription(request()));
        }
    }

    @Test
    void createSubscription_paid_success() {
        Subscription saved = new Subscription();
        saved.setId(100L);
        saved.setStatus(SubscriptionStatus.PENDING);
        saved.setPlan(activePlan());
        saved.setPlanVersion(version(false));

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(activePlan()));
            when(subscriptionRepository
                    .existsByProjectAndPlanAndExternalUserIdAndStatus(
                            any(), any(), any(), any()))
                    .thenReturn(false);
            when(planVersionRepository.findByPlanAndIsCurrentTrue(any()))
                    .thenReturn(Optional.of(version(false)));
            when(subscriptionRepository.save(any()))
                    .thenReturn(saved);

            service.createSubscription(request());

            verify(paymentEventPublisher, times(1))
                    .publishPaymentRequest(any());
        }
    }

    @Test
    void createSubscription_freeTrial_success() {
        Subscription saved = new Subscription();
        saved.setId(100L);
        saved.setPlan(activePlan());
        saved.setPlanVersion(version(true));

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(planRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(activePlan()));
            when(subscriptionRepository
                    .existsByProjectAndPlanAndExternalUserIdAndStatus(
                            any(), any(), any(), any()))
                    .thenReturn(false);
            when(planVersionRepository.findByPlanAndIsCurrentTrue(any()))
                    .thenReturn(Optional.of(version(true)));
            when(subscriptionRepository.save(any()))
                    .thenReturn(saved);

            var response = service.createSubscription(request());

            assertEquals(SubscriptionStatus.ACTIVE, response.getStatus());
            verify(paymentEventPublisher, never())
                    .publishPaymentRequest(any());
        }
    }

    // =========================================================
    // PAYMENT SUCCESS
    // =========================================================

    @Test
    void handlePaymentSuccess_notFound() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalStateException.class,
                    () -> service.handlePaymentSuccess(1L, 1L));
        }
    }

    @Test
    void handlePaymentSuccess_idempotent() {
        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.ACTIVE);

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(sub));

            service.handlePaymentSuccess(1L, 1L);

            verify(subscriptionRepository, never()).save(any());
        }
    }

    @Test
    void handlePaymentSuccess_activate() {
        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.PENDING);
        sub.setPlanVersion(version(false));

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(sub));

            service.handlePaymentSuccess(1L, 1L);

            assertEquals(SubscriptionStatus.ACTIVE, sub.getStatus());
        }
    }

    // =========================================================
    // PAYMENT FAILURE
    // =========================================================

    @Test
    void handlePaymentFailure_notFound() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalStateException.class,
                    () -> service.handlePaymentFailure(1L, 1L, 1));
        }
    }

    @Test
    void handlePaymentFailure_suspend() {
        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.PENDING);

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(sub));

            service.handlePaymentFailure(1L, 1L, 1);

            assertEquals(SubscriptionStatus.SUSPENDED, sub.getStatus());
        }
    }

    @Test
    void handlePaymentFailure_cancel() {
        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.PENDING);

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(sub));

            service.handlePaymentFailure(1L, 1L, 3);

            assertEquals(SubscriptionStatus.CANCELLED, sub.getStatus());
        }
    }

    // =========================================================
    // CANCEL SUBSCRIPTION
    // =========================================================

    @Test
    void cancelSubscription_notFound() {
        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalStateException.class,
                    () -> service.cancelSubscription(1L));
        }
    }

    @Test
    void cancelSubscription_idempotent() {
        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.CANCELLED);
        sub.setPlan(activePlan());
        sub.setPlanVersion(version(false));

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(sub));

            service.cancelSubscription(1L);

            verify(subscriptionRepository, never()).save(any());
        }
    }

    @Test
    void cancelSubscription_success() {
        Subscription sub = new Subscription();
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setPlan(activePlan());
        sub.setPlanVersion(version(false));

        try (MockedStatic<TenantContext> mocked = mockStatic(TenantContext.class)) {

            mocked.when(TenantContext::getTenantId).thenReturn("tenant1");
            when(projectRepository.findByTenantId("tenant1"))
                    .thenReturn(Optional.of(project()));
            when(subscriptionRepository.findByIdAndProject(any(), any()))
                    .thenReturn(Optional.of(sub));

            service.cancelSubscription(1L);

            assertEquals(SubscriptionStatus.CANCELLED, sub.getStatus());
        }
    }
}