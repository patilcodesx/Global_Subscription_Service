package com.subscriptionBilling.shopcardd.Repository;



import com.subscriptionBilling.shopcardd.Model.core.Project;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

        boolean existsByProjectName(String projectName);

        boolean existsByCompanyName(String companyName);

        boolean existsByEmail(String email);

    Optional<Project> findByEmail(String email);

    Optional<Project> findByTenantId(String tenantId);

    @Query("select p.tenantId from Project p where p.id = :projectId")
    String findTenantIdByProjectId(@Param("projectId") Long projectId);

}


