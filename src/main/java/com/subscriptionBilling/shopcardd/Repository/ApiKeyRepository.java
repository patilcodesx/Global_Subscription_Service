package com.subscriptionBilling.shopcardd.Repository;




import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyAndActiveTrue(String Key);
}
