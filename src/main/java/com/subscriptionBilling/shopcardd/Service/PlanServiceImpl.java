package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.UpdatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;
import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.enums.BillingCycle;
import com.subscriptionBilling.shopcardd.Repository.PlanRepository;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.exception.BadRequestException;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.ConfigurationException;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final ProjectRepository projectRepository;

    // 🔹 CREATE PLAN
    @Override
    public PlanResponse createPlan(CreatePlanRequest request)  {

        Project project = getCurrentProject();

        // Name uniqueness per tenant
        if (planRepository.existsByProjectAndNameAndActive(project, request.getName(),true)) {
            throw new IllegalArgumentException(
                    "An active plan with this name already exists"
            );
        }


        // FREE_TRIAL rule
        if (request.getBillingCycle() == BillingCycle.FREE_TRIAL
                && request.getPrice().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("FREE_TRIAL plan must have price 0");
        }

        Plan plan = new Plan();
        plan.setName(request.getName());
        plan.setPrice(request.getPrice());
        plan.setBillingCycle(request.getBillingCycle());
        plan.setProject(project);
        plan.setActive(true);

        Plan savedPlan = planRepository.save(plan);

        return toResponse(savedPlan);
    }

    // 🔹 GET ALL ACTIVE PLANS
    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> getAllActivePlans() {

        Project project = getCurrentProject();

        return planRepository.findByProjectAndActiveTrue(project)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // 🔹 UPDATE PLAN (NO PRICE CHANGE)
    @Override
    public PlanResponse updatePlan(Long planId, UpdatePlanRequest request) {

        Project project = getCurrentProject();

        Plan plan = planRepository.findByIdAndProject(planId, project)
                .orElseThrow(() -> new IllegalStateException("Plan not found"));



        // Name uniqueness (ignore self)
        if (plan.getActive()
                && !plan.getName().equals(request.getName())
                && planRepository.existsByProjectAndNameAndActive(project, request.getName(),true)) {

            throw new IllegalArgumentException(
                    "Another active plan with this name already exists"
            );
        }


        plan.setName(request.getName());
        plan.setBillingCycle(request.getBillingCycle());

        Plan updated = planRepository.save(plan);
        return toResponse(updated);
    }

    // 🔹 DEACTIVATE PLAN (SOFT DELETE)
    @Override
    public void deactivatePlan(Long planId) {

        Project project = getCurrentProject();

        Plan plan = planRepository.findByIdAndProject(planId, project)
                .orElseThrow(() -> new IllegalStateException("Plan not found"));

        boolean inactiveExists =
                planRepository.existsByProjectAndNameAndActive(
                        project,
                        plan.getName(),
                        false
                );

        if (inactiveExists) {
            throw new BadRequestException(
                    "An inactive version of this plan already exists"
            );
        }

        plan.setActive(false);
        planRepository.save(plan);
    }

    // 🔒 HELPER — current tenant project
    private Project getCurrentProject() {
        String tenantId = TenantContext.getTenantId();

        return projectRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalStateException("Invalid tenant"));
    }

    // 🔒 ENTITY → DTO mapper
    private PlanResponse toResponse(Plan plan) {
        return PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .price(plan.getPrice())
                .billingCycle(plan.getBillingCycle())
                .active(plan.getActive())
                .build();
    }
}
