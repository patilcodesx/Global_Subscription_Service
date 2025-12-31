package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;


    public ApiKey createApiKey(Project project) {

        log.info("Generating API key for projectId={}", project.getId());
        ApiKey apiKey = new ApiKey();
        apiKey.setKey(generateKey());
        apiKey.setActive(true);
        apiKey.setProject(project);


        ApiKey savedKey = apiKeyRepository.save(apiKey);

        log.info("API key generated successfully for projectId={}", project.getId());

        return savedKey;

    }

    private String generateKey() {
        return "sk_" + UUID.randomUUID()
                .toString()
                .replace("-", "");
    }
}
