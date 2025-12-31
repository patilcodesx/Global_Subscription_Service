package com.subscriptionBilling.shopcardd.Repository;



import com.subscriptionBilling.shopcardd.Model.core.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

        boolean existsByProjectName(String projectName);

        boolean existsByCompanyName(String companyName);

        boolean existsByEmail(String email);
    }


