package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.response.ApiCredentialsResponse;
import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import com.subscriptionBilling.shopcardd.security.crypto.EncryptionService;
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
    private final EncryptionService encryptionService;


    public ApiCredentialsResponse createApiKey(Project project) {

        log.info("Generating API credentials for projectId={}", project.getId());

        String apiKey = generateApiKey();
        String appId = generateAppId();
        String secretKey = generateSecretKey();

        String encryptedSecretKey =
                encryptionService.encrypt(secretKey);

        ApiKey apiKeyEntity = new ApiKey();

        apiKeyEntity.setKeyHash(passwordEncoder.encode(apiKey));
        apiKeyEntity.setAppId(appId);
        apiKeyEntity.setSecretKeyEncrypted(encryptedSecretKey);
        apiKeyEntity.setActive(true);
        apiKeyEntity.setProject(project);

        apiKeyRepository.save(apiKeyEntity);

        ApiCredentialsResponse response = new ApiCredentialsResponse();

        response.setApiKey(apiKey);
        response.setAppId(appId);
        response.setSecretKey(secretKey);

        return response;
    }

   // public String rotateApiKey(Project project) {
//    public String rotateApiKey(Project project) {

//         log.info("Rotating API key for projectId={}", project.getId());

//         // deactivate old key
//         apiKeyRepository
//                 .findByProjectAndActiveTrue(project)
//                 .ifPresent(oldKey -> {
//                     oldKey.setActive(false);
//                     apiKeyRepository.save(oldKey);
//                 });

//         // generate new api key
//         String newApiKey = generateApiKey();

//         ApiKey newKey = new ApiKey();

//         newKey.setActive(true);
//         newKey.setProject(project);
//         newKey.setKeyHash(passwordEncoder.encode(newApiKey));

//         // reuse existing appId & secretKey if needed
//         newKey.setAppId("app_" + UUID.randomUUID().toString().substring(0,10));

//         String secretKey = generateSecretKey();
//         newKey.setSecretKeyEncrypted(
//                 encryptionService.encrypt(secretKey)
//         );

//         apiKeyRepository.save(newKey);

//         return newApiKey;
//     }


public ApiCredentialsResponse rotateApiKey(Project project) {

        log.info("Rotating API key for projectId={}", project.getId());

        // deactivate old key
        apiKeyRepository
                .findByProjectAndActiveTrue(project)
                .ifPresent(oldKey -> {
                    oldKey.setActive(false);
                    apiKeyRepository.save(oldKey);
                });

        // generate new credentials
        String newApiKey = generateApiKey();
        String newAppId = generateAppId();
        String newSecretKey = generateSecretKey();

        ApiKey newKey = new ApiKey();
        newKey.setActive(true);
        newKey.setProject(project);
        newKey.setKeyHash(passwordEncoder.encode(newApiKey));
        newKey.setAppId(newAppId);
        newKey.setSecretKeyEncrypted(encryptionService.encrypt(newSecretKey));

        apiKeyRepository.save(newKey);

        log.info("API key rotated successfully for projectId={}", project.getId());

        // ← FIXED: return all 3 credentials
        ApiCredentialsResponse response = new ApiCredentialsResponse();
        response.setApiKey(newApiKey);
        response.setAppId(newAppId);
        response.setSecretKey(newSecretKey);

        return response;
    }

    private String generateApiKey() {
        return "sk_" + UUID.randomUUID()
                .toString()
                .replace("-", "");
    }

    private String generateAppId() {
        return "app_" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12);
    }

    private String generateSecretKey() {
        return "sec_" + UUID.randomUUID()
                .toString()
                .replace("-", "");
    }
}