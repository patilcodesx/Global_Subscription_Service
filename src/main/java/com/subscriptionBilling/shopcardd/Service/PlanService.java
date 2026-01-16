package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.UpdatePlanRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.PlanResponse;

import javax.naming.ConfigurationException;
import java.util.List;

public interface PlanService {

    PlanResponse createPlan(CreatePlanRequest request) throws ConfigurationException;

    List<PlanResponse> getAllActivePlans();

    PlanResponse updatePlan(Long planId, UpdatePlanRequest request);

    void deactivatePlan(Long planId);
}
