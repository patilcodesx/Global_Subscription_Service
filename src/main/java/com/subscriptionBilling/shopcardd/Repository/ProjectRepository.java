package com.subscriptionBilling.shopcardd.Repository;



import com.subscriptionBilling.shopcardd.Model.core.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

        boolean existsByProjectName(String projectName);

        boolean existsByCompanyName(String companyName);

        boolean existsByEmail(String email);

    Optional<Project> findByEmail(String email);

    Optional<Project> findByTenantId(String tenantId);
}


