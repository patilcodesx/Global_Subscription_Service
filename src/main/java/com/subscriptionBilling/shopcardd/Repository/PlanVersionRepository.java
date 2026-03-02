package com.subscriptionBilling.shopcardd.Repository;

import com.subscriptionBilling.shopcardd.Model.core.Plan;
import com.subscriptionBilling.shopcardd.Model.core.PlanVersion;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlanVersionRepository extends JpaRepository<PlanVersion, Long> {

    Optional<PlanVersion> findByPlanAndIsCurrentTrue(Plan plan);

    List<PlanVersion> findByPlanOrderByVersionDesc(Plan plan);

    boolean existsByPlanAndIsCurrentTrue(Plan plan);

    @Modifying
    @Query("""
    update PlanVersion pv
    set pv.isCurrent = false
    where pv.plan = :plan and pv.isCurrent = true""")
    void markAllNonCurrent(@Param("plan") Plan plan);

    Optional<PlanVersion> findByIdAndPlan(Long id, Plan plan);


}
