package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;


    public ApiKey createApiKey(Project project) {

        ApiKey apiKey = new ApiKey();
        apiKey.setKey(generateKey());
        apiKey.setActive(true);
        apiKey.setProject(project);

        return apiKeyRepository.save(apiKey);
    }

    private String generateKey() {
        return "sk_" + UUID.randomUUID()
                .toString()
                .replace("-", "");
    }
}
