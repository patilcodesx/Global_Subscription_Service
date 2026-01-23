package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateSubscriptionRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PaymentCallbackRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.SubscriptionResponse;
import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.Subscription;
import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import com.subscriptionBilling.shopcardd.Model.enums.SubscriptionStatus;
import com.subscriptionBilling.shopcardd.Repository.PlanRepository;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.Repository.SubscriptionRepository;
import com.subscriptionBilling.shopcardd.exception.BadRequestException;
import com.subscriptionBilling.shopcardd.exception.ConflictException;
import com.subscriptionBilling.shopcardd.exception.ResourceNotFoundException;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.subscriptionBilling.shopcardd.Model.enums.BillingCycle.*;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final ProjectRepository projectRepository;

    @Override
    public SubscriptionResponse createSubscription(CreateSubscriptionRequest request) {

        Project project = getCurrentProject();

        Plan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new BadRequestException("Plan not found"));


        boolean alreadySubscribed =
                subscriptionRepository.existsByProjectAndPlanAndCustomerIdAndStatusIn(
                        project,
                        plan,
                        request.getCustomerId(),
                        List.of(
                                SubscriptionStatus.PENDING,
                                SubscriptionStatus.ACTIVE
                        )
                );

        if (alreadySubscribed) {
            throw new ConflictException(
                    "Customer already has a pending or active subscription for this plan"
            );
        }

        Subscription subscription = new Subscription();
        subscription.setProject(project);
        subscription.setPlan(plan);
        subscription.setCustomerId(request.getCustomerId());

        // 🔴 Correct status
        subscription.setStatus(SubscriptionStatus.PENDING);

        // 🔴 Dates will be set after payment success
        subscription.setStartDate(null);
        subscription.setEndDate(null);

        Subscription saved = subscriptionRepository.save(subscription);

        return SubscriptionResponse.builder()
                .id(saved.getId())
                .customerId(saved.getCustomerId())
                .planId(saved.getPlan().getId())
                .status(saved.getStatus())
                .startDate(saved.getStartDate())
                .endDate(saved.getEndDate())
                .build();
    }



    @Override
    public void cancelSubscription(Long subscriptionId) {

        Project project = getCurrentProject();

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));

        // Tenant safety
        if (!subscription.getProject().getId().equals(project.getId())) {
            throw new BadRequestException("Subscription does not belong to this tenant");
        }

        // Status validation
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new BadRequestException(
                    "Only active subscriptions can be cancelled"
            );
        }

        // Cancel
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscriptionRepository.save(subscription);
    }


    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionsByCustomer(Long customerId) {

        Project project = getCurrentProject();

        return subscriptionRepository.findByProjectAndCustomerId(project, customerId)
                .stream()
                .map(subscription -> SubscriptionResponse.builder()
                        .id(subscription.getId())
                        .customerId(subscription.getCustomerId())
                        .planId(subscription.getPlan().getId())
                        .status(subscription.getStatus())
                        .startDate(subscription.getStartDate())
                        .endDate(subscription.getEndDate())
                        .build()
                )
                .toList();
    }

    @Override
    @Transactional
    public void handlePaymentCallback(PaymentCallbackRequest request) {

        Subscription subscription = subscriptionRepository
                .findById(request.getSubscriptionId())
                .orElseThrow(() -> new BadRequestException("Subscription not found"));

        // Safety check
        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            throw new BadRequestException("Subscription is not in pending state");
        }


        subscriptionRepository.save(subscription);
    }



    // 🔒 Helper
    private Project getCurrentProject() {
        String tenantId = TenantContext.getTenantId();
        return projectRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new BadRequestException("Invalid tenant"));
    }
    private LocalDateTime calculateEndDate(
            LocalDateTime startDate,
            BillingCycle billingCycle
    ) {
        return switch (billingCycle) {
            case MONTHLY -> startDate.plusMonths(1);
            case QUARTERLY -> startDate.plusMonths(3);
            case SIX_MONTHS -> startDate.plusMonths(6);
            case YEARLY -> startDate.plusYears(1);
            case FREE_TRIAL -> startDate.plusDays(7);
        };
    }

}
