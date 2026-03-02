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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanServiceImpl implements PlanService {

    private static final Logger log = LoggerFactory.getLogger(PlanServiceImpl.class);

    private final PlanRepository planRepository;
    private final PlanVersionRepository planVersionRepository;
    private final ProjectRepository projectRepository;

    // 🔹 CREATE PLAN + VERSION 1
    @Override
    public PlanResponse createPlan(CreatePlanRequest request) {

        log.info("Creating plan with name: {}", request.getName());

        Project project = getCurrentProject();

        if (planRepository.existsByProjectAndName(project, request.getName())) {
            log.warn("Plan creation failed. Plan name already exists: {}", request.getName());
            throw new IllegalArgumentException("Plan name already exists");
        }

        Plan plan = new Plan();
        plan.setName(request.getName());
        plan.setDisplayName(request.getDisplayName());
        plan.setDescription(request.getDescription());
        plan.setActive(true);
        plan.setProject(project);

        Plan savedPlan = planRepository.save(plan);
        log.debug("Plan saved with id: {}", savedPlan.getId());

        PlanVersion version = new PlanVersion();
        version.setPlan(savedPlan);
        version.setVersion(1);
        version.setIsCurrent(true);
        version.setDurationInDays(request.getDurationInDays());

        if (Boolean.TRUE.equals(request.getFreeTrial())) {

            if (request.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0) {
                throw new IllegalArgumentException("Free trial plan must have price 0");
            }

            version.setPrice(java.math.BigDecimal.ZERO);
            version.setFreeTrial(true);

        } else {

            if (request.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Paid plan must have price greater than 0");
            }

            version.setPrice(request.getPrice());
            version.setFreeTrial(false);
        }

        for (PlanFeatureRequest f : request.getFeatures()) {
            PlanFeature feature = new PlanFeature();
            feature.setKey(f.getKey());
            feature.setValue(f.getValue());
            feature.setPlanVersion(version);
            version.getFeatures().add(feature);
        }

        PlanVersion savedVersion = planVersionRepository.saveAndFlush(version);
        log.info("Plan created successfully. PlanId={}, Version={}",
                savedPlan.getId(), savedVersion.getVersion());

        return toResponse(savedPlan, savedVersion);
    }

    // 🔹 UPDATE DISPLAY (SAFE)
    @Override
    public PlanResponse updatePlanDisplay(Long planId, PlanDisplayUpdateRequest request) {

        log.info("Updating plan display. PlanId={}", planId);

        Plan plan = getPlan(planId);

        plan.setDisplayName(request.getDisplayName());
        plan.setDescription(request.getDescription());

        Plan updated = planRepository.save(plan);

        PlanVersion currentVersion =
                planVersionRepository.findByPlanAndIsCurrentTrue(plan)
                        .orElseThrow(() -> {
                            log.error("Current version missing for planId={}", planId);
                            return new IllegalStateException("Current version missing");
                        });

        log.info("Plan display updated successfully. PlanId={}", planId);
        return toResponse(updated, currentVersion);
    }

    // 🔹 CREATE NEW VERSION (PRICE / FEATURES CHANGE)
    @Override
    @Transactional
    public PlanResponse createNewVersion(Long planId, PlanVersionUpdateRequest request) {

        log.info("Creating new version for planId={}", planId);

        Plan plan = getPlan(planId);

        planVersionRepository.markAllNonCurrent(plan);
        log.debug("Marked existing versions as non-current for planId={}", planId);

        Integer lastVersion = planVersionRepository
                .findByPlanOrderByVersionDesc(plan)
                .stream()
                .findFirst()
                .map(PlanVersion::getVersion)
                .orElse(0);

        PlanVersion newVersion = new PlanVersion();
        newVersion.setPlan(plan);
        newVersion.setVersion(lastVersion + 1);
        newVersion.setIsCurrent(true);
        if (Boolean.TRUE.equals(request.getFreeTrial())) {

            if (request.getPrice().compareTo(java.math.BigDecimal.ZERO) > 0) {
                throw new IllegalArgumentException("Free trial plan must have price 0");
            }

            newVersion.setPrice(java.math.BigDecimal.ZERO);
            newVersion.setFreeTrial(true);

        } else {

            if (request.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Paid plan must have price greater than 0");
            }

            newVersion.setPrice(request.getPrice());
            newVersion.setFreeTrial(false);
        }
        newVersion.setDurationInDays(request.getDurationInDays());

        for (PlanFeatureRequest f : request.getFeatures()) {
            PlanFeature feature = new PlanFeature();
            feature.setKey(f.getKey());
            feature.setValue(f.getValue());
            feature.setPlanVersion(newVersion);
            newVersion.getFeatures().add(feature);
        }

        PlanVersion saved = planVersionRepository.save(newVersion);
        log.info("New version created. PlanId={}, Version={}",
                planId, saved.getVersion());

        return toResponse(plan, saved);
    }

    @Override
    @Transactional
    public PlanResponse setDefaultVersion(Long planId, Long versionId) {

        log.info("Setting default version. PlanId={}, VersionId={}", planId, versionId);

        Plan plan = getPlan(planId);

        PlanVersion version = planVersionRepository
                .findByIdAndPlan(versionId, plan)
                .orElseThrow(() -> {
                    log.error("Version not found. VersionId={}", versionId);
                    return new IllegalStateException("Version not found");
                });

        // Step 1: Remove current flag from all
        planVersionRepository.markAllNonCurrent(plan);

        // Step 2: Make selected one current
        version.setIsCurrent(true);

        PlanVersion saved = planVersionRepository.save(version);

        log.info("Default version updated. PlanId={}, Version={}",
                planId, saved.getVersion());

        return toResponse(plan, saved);
    }


    // 🔹 GET ALL PLANS (WITH CURRENT VERSION)
    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> getAllPlans() {

        log.debug("Fetching all plans for current tenant");

        Project project = getCurrentProject();

        List<PlanResponse> plans = planRepository.findByProject(project)
                .stream()
                .flatMap(plan ->
                        planVersionRepository.findByPlanAndIsCurrentTrue(plan)
                                .map(version -> java.util.stream.Stream.of(toResponse(plan, version)))
                                .orElseGet(java.util.stream.Stream::empty)
                )
                .toList();

        log.info("Fetched {} plans for tenant", plans.size());
        return plans;
    }

    // ================= HELPERS =================

    private Plan getPlan(Long planId) {
        Project project = getCurrentProject();
        return planRepository.findByIdAndProject(planId, project)
                .orElseThrow(() -> {
                    log.error("Plan not found. PlanId={}", planId);
                    return new IllegalStateException("Plan not found");
                });
    }

    private Project getCurrentProject() {
        String tenantId = TenantContext.getTenantId();
        return projectRepository.findByTenantId(tenantId)
                .orElseThrow(() -> {
                    log.error("Invalid tenant. TenantId={}", tenantId);
                    return new IllegalStateException("Invalid tenant");
                });
    }

    private PlanResponse toResponse(Plan plan, PlanVersion version) {
        return PlanResponse.builder()
                .id(plan.getId())
                .name(plan.getName())
                .displayName(plan.getDisplayName())
                .description(plan.getDescription())
                .version(version.getVersion())
                .price(version.getPrice())
                .durationInDays(version.getDurationInDays())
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
