package com.subscriptionBilling.shopcardd.Repository;

import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<Plan, Long> {

    // Get all ACTIVE plans for a tenant
    List<Plan> findByProjectAndActiveTrue(Project project);

    //  Get ACTIVE plan by ID for a tenant
    Optional<Plan> findByIdAndProjectAndActiveTrue(Long id, Project project);

    //  Check plan name uniqueness inside tenant
    boolean existsByProjectAndNameAndActive(Project project, String name,Boolean active);


    // Used while deactivating or fetching old plans
    Optional<Plan> findByIdAndProject(Long id, Project project);
}
