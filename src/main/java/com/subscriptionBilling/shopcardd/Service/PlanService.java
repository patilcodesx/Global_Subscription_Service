package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanDisplayUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.PlanVersionUpdateRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;

import java.util.List;

public interface PlanService {

    PlanResponse createPlan(CreatePlanRequest request);

    PlanResponse updatePlanDisplay(Long planId, PlanDisplayUpdateRequest request);

    PlanResponse createNewVersion(Long planId, PlanVersionUpdateRequest request);

    List<PlanResponse> getAllPlans();

    PlanResponse setDefaultVersion(Long planId, Long versionId);

}
