package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanDisplayUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanVersionUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;
import com.subscriptionBilling.shopcardd.Service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    private static final Logger log =
            LoggerFactory.getLogger(PlanController.class);

    private final PlanService planService;

    // 🔹 1. CREATE PLAN (Plan + Version 1)
    @PostMapping
    public PlanResponse createPlan(
            @RequestBody @Valid CreatePlanRequest request
    ) {
        log.info("API request: Create Plan, name={}", request.getName());
        return planService.createPlan(request);
    }

    // 🔹 2. UPDATE DISPLAY (SAFE)
    @PutMapping("/{planId}/display")
    public PlanResponse updatePlanDisplay(
            @PathVariable Long planId,
            @RequestBody @Valid PlanDisplayUpdateRequest request
    ) {
        log.info("API request: Update Plan Display, planId={}", planId);
        return planService.updatePlanDisplay(planId, request);
    }

    // 🔹 3. CREATE NEW VERSION (PRICE / FEATURES CHANGE)
    @PostMapping("/{planId}/versions")
    public PlanResponse createNewVersion(
            @PathVariable Long planId,
            @RequestBody @Valid PlanVersionUpdateRequest request
    ) {
        log.info("API request: Create New Plan Version, planId={}", planId);
        return planService.createNewVersion(planId, request);
    }

    // 🔹 4. GET ALL PLANS (WITH CURRENT VERSION)
    @GetMapping
    public List<PlanResponse> getAllPlans() {
        log.debug("API request: Get All Plans");
        return planService.getAllPlans();
    }

    // 🔹 5. SET DEFAULT VERSION (ROLLBACK)
    @PostMapping("/{planId}/versions/{versionId}/set-default")
    public PlanResponse setDefaultVersion(
            @PathVariable Long planId,
            @PathVariable Long versionId
    ) {
        log.info("API request: Set Default Version, planId={}, versionId={}",
                planId, versionId);

        return planService.setDefaultVersion(planId, versionId);
    }

}
