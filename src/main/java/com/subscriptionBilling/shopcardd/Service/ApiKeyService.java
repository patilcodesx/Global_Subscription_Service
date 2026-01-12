package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final PasswordEncoder passwordEncoder;
    private final ApiKeyRepository apiKeyRepository;


    public String createApiKey(Project project) {

        log.info("Generating API key for projectId={}", project.getId());
        String plainApiKey = generateKey();

        ApiKey apiKey = new ApiKey();
        apiKey.setKeyHash(
                passwordEncoder.encode(plainApiKey));

        apiKey.setActive(true);
        apiKey.setProject(project);


        ApiKey savedKey = apiKeyRepository.save(apiKey);

        log.info("API key generated successfully for projectId={}", project.getId());

        return plainApiKey;

    }
    public String rotateApiKey(Project project) {

        log.info("Rotating API key for projectId={}", project.getId());

        // 1. Deactivate old key
        apiKeyRepository
                .findByProjectAndActiveTrue(project)
                .ifPresent(oldKey -> {
                    oldKey.setActive(false);
                    apiKeyRepository.save(oldKey);
                });

        // 2. Generate new key
        String plainApiKey = generateKey();

        ApiKey newKey = new ApiKey();
        newKey.setActive(true);
        newKey.setProject(project);
        newKey.setKeyHash(passwordEncoder.encode(plainApiKey));

        apiKeyRepository.save(newKey);

        log.info("API key rotated successfully for projectId={}", project.getId());

        // ⚠️ RETURN ONLY PLAIN KEY (ONCE)
        return plainApiKey;
    }


    private String generateKey() {
        return "sk_" + UUID.randomUUID()
                .toString()
                .replace("-", "");
    }
}
