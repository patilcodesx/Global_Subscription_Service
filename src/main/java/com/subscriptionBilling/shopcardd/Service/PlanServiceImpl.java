package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanDisplayUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanFeatureRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanVersionUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanFeatureResponse;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;
import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.PlanFeature;
import com.subscriptionBilling.shopcardd.Model.core.PlanVersion;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.PlanRepository;
import com.subscriptionBilling.shopcardd.Repository.PlanVersionRepository;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final ProjectRepository projectRepository;

    // 🔹 CREATE PLAN + VERSION 1
    @Override
    public PlanResponse createPlan(CreatePlanRequest request) {

        Project project = getCurrentProject();

        if (planRepository.existsByProjectAndName(project, request.getName())) {
            throw new IllegalArgumentException("Plan name already exists");
        }

        // 1️⃣ Create Plan
        Plan plan = new Plan();
        plan.setName(request.getName());
        plan.setDisplayName(request.getDisplayName());
        plan.setDescription(request.getDescription());
        plan.setActive(true);
        plan.setLatest(true);
        plan.setProject(project);

        Plan savedPlan = planRepository.save(plan);

        // 2️⃣ Create Version 1
        PlanVersion version = new PlanVersion();
        version.setPlan(savedPlan);
        version.setVersion(1);
        version.setIsCurrent(true);
        version.setPrice(request.getPrice());
        version.setBillingCycle(request.getBillingCycle());

        // 3️⃣ Features
        for (PlanFeatureRequest f : request.getFeatures()) {
            PlanFeature feature = new PlanFeature();
            feature.setKey(f.getKey());
            feature.setValue(f.getValue());
            feature.setPlanVersion(version);
            version.getFeatures().add(feature);
        }

        PlanVersion savedVersion = planVersionRepository.saveAndFlush(version);


        return toResponse(savedPlan, savedVersion);
    }

    // 🔹 UPDATE DISPLAY (SAFE)
    @Override
    public PlanResponse updatePlanDisplay(Long planId, PlanDisplayUpdateRequest request) {

        Plan plan = getPlan(planId);

        plan.setDisplayName(request.getDisplayName());
        plan.setDescription(request.getDescription());

        Plan updated = planRepository.save(plan);

        PlanVersion currentVersion =
                planVersionRepository.findByPlanAndIsCurrentTrue(plan)
                        .orElseThrow(() -> new IllegalStateException("Current version missing"));

        return toResponse(updated, currentVersion);
    }

    // 🔹 CREATE NEW VERSION (PRICE / FEATURES CHANGE)
    @Override
    @Transactional
    public PlanResponse createNewVersion(Long planId, PlanVersionUpdateRequest request) {

        Plan plan = getPlan(planId);

        // 1️⃣ mark existing current version false (SAFE)
        planVersionRepository.markAllNonCurrent(plan);

        // 2️⃣ find last version number
        Integer lastVersion = planVersionRepository
                .findByPlanOrderByVersionDesc(plan)
                .stream()
                .findFirst()
                .map(PlanVersion::getVersion)
                .orElse(0);

        // 3️⃣ create new version
        PlanVersion newVersion = new PlanVersion();
        newVersion.setPlan(plan);
        newVersion.setVersion(lastVersion + 1);
        newVersion.setIsCurrent(true);
        newVersion.setPrice(request.getPrice());
        newVersion.setBillingCycle(request.getBillingCycle());

        for (PlanFeatureRequest f : request.getFeatures()) {
            PlanFeature feature = new PlanFeature();
            feature.setKey(f.getKey());
            feature.setValue(f.getValue());
            feature.setPlanVersion(newVersion);
            newVersion.getFeatures().add(feature);
        }

        PlanVersion saved = planVersionRepository.save(newVersion);

        return toResponse(plan, saved);
    }

    // 🔹 GET ALL PLANS (WITH CURRENT VERSION)
    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> getAllPlans() {

        Project project = getCurrentProject();

        return planRepository.findByProject(project)
                .stream()
                .flatMap(plan ->
                        planVersionRepository.findByPlanAndIsCurrentTrue(plan)
                                .map(version -> java.util.stream.Stream.of(toResponse(plan, version)))
                                .orElseGet(java.util.stream.Stream::empty)
                )
                .toList();
    }


    // ================= HELPERS =================

    private Plan getPlan(Long planId) {
        Project project = getCurrentProject();
        return planRepository.findByIdAndProject(planId, project)
                .orElseThrow(() -> new IllegalStateException("Plan not found"));
    }

    private Project getCurrentProject() {
        String tenantId = TenantContext.getTenantId();
        return projectRepository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalStateException("Invalid tenant"));
    }

    private PlanResponse toResponse(Plan plan, PlanVersion version) {
        return PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .displayName(plan.getDisplayName())
                .description(plan.getDescription())
                .version(version.getVersion())
                .price(version.getPrice())
                .billingCycle(version.getBillingCycle())
                .features(
                        version.getFeatures()
                                .stream()
                                .map(f -> PlanFeatureResponse.builder()
                                        .key(f.getKey())
                                        .value(f.getValue())
                                        .build())
                                .toList()
                )
                .build();
    }
}
