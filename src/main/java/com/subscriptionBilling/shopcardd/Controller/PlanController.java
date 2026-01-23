package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanDisplayUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanVersionUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;
import com.subscriptionBilling.shopcardd.Service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    // 🔹 1. CREATE PLAN (Plan + Version 1)
    @PostMapping
    public PlanResponse createPlan(
            @RequestBody @Valid CreatePlanRequest request
    ) {
        return planService.createPlan(request);
    }

    // 🔹 2. UPDATE DISPLAY (SAFE)
    @PutMapping("/{planId}/display")
    public PlanResponse updatePlanDisplay(
            @PathVariable Long planId,
            @RequestBody @Valid PlanDisplayUpdateRequest request
    ) {
        return planService.updatePlanDisplay(planId, request);
    }

    // 🔹 3. CREATE NEW VERSION (PRICE / FEATURES CHANGE)
    @PostMapping("/{planId}/versions")
    public PlanResponse createNewVersion(
            @PathVariable Long planId,
            @RequestBody @Valid PlanVersionUpdateRequest request
    ) {
        return planService.createNewVersion(planId, request);
    }

    // 🔹 4. GET ALL PLANS (WITH CURRENT VERSION)
    @GetMapping
    public List<PlanResponse> getAllPlans() {
        return planService.getAllPlans();
    }
}
