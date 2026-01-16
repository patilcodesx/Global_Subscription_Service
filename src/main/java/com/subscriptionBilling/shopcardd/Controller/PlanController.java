package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.UpdatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;
import com.subscriptionBilling.shopcardd.Service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.naming.ConfigurationException;
import java.util.List;

@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;

    // 🔹 CREATE PLAN
    @PostMapping
    public PlanResponse createPlan(@RequestBody @Valid CreatePlanRequest request) throws ConfigurationException {
        return planService.createPlan(request);
    }

    // 🔹 GET ALL ACTIVE PLANS (tenant scoped)
    @GetMapping
    public List<PlanResponse> getAllPlans() {
        return planService.getAllActivePlans();
    }

    // 🔹 UPDATE PLAN (no price update)
    @PutMapping("/{planId}")
    public PlanResponse updatePlan(
            @PathVariable Long planId,
            @RequestBody @Valid UpdatePlanRequest request) {

        return planService.updatePlan(planId, request);
    }

    // 🔹 DEACTIVATE PLAN (soft delete)
    @PatchMapping("/{planId}/deactivate")
    public void deactivatePlan(@PathVariable Long planId) {
        planService.deactivatePlan(planId);
    }
}
