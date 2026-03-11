package com.subscriptionBilling.shopcardd.Repository;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {


    Optional<ApiKey> findByProjectAndActiveTrue(Project project);

    Optional<ApiKey> findByAppIdAndActiveTrue(String appId);
}