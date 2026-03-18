package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.RotateApiKeyRequest;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.Service.ApiKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.subscriptionBilling.shopcardd.Dtos.response.ApiCredentialsResponse;
import java.util.Map;

@RestController
@RequestMapping("/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ProjectRepository projectRepository;
    private final ApiKeyService apiKeyService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/rotate")
    public Map<String, String> rotateApiKey(
            @RequestBody @Valid RotateApiKeyRequest request
    ) {

        Project project = projectRepository
                .findByEmail(request.getEmail().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), project.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        // String newApiKey = apiKeyService.rotateApiKey(project);

        // return Map.of(
        //         "message", "API key rotated successfully",
        //         "apiKey", newApiKey
        // );

        ApiCredentialsResponse credentials = apiKeyService.rotateApiKey(project);

return Map.of(
        "message", "API key rotated successfully",
        "apiKey", credentials.getApiKey(),
        "appId", credentials.getAppId(),
        "secretKey", credentials.getSecretKey()
);
    }
}
