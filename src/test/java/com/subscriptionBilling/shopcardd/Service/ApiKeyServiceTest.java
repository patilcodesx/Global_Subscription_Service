package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.response.ApiCredentialsResponse;
import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import com.subscriptionBilling.shopcardd.security.crypto.EncryptionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @Mock
    private EncryptionService encryptionService;

    @InjectMocks
    private ApiKeyService apiKeyService;

    /* =========================================================
       CREATE API KEY
       ========================================================= */

    @Test
    void createApiKey_success() {

        Project project = new Project();
        project.setId(1L);

        when(passwordEncoder.encode(any()))
                .thenReturn("encodedApiKey");

        when(encryptionService.encrypt(any()))
                .thenReturn("encryptedSecretKey");

        when(apiKeyRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ApiCredentialsResponse credentials =
                apiKeyService.createApiKey(project);

        assertNotNull(credentials);

        assertNotNull(credentials.getApiKey());
        assertNotNull(credentials.getAppId());
        assertNotNull(credentials.getSecretKey());

        assertTrue(credentials.getApiKey().startsWith("sk_"));
        assertTrue(credentials.getAppId().startsWith("app_"));
        assertTrue(credentials.getSecretKey().startsWith("sec_"));

        verify(passwordEncoder, times(1)).encode(any());
        verify(encryptionService, times(1)).encrypt(any());
        verify(apiKeyRepository, times(1)).save(any(ApiKey.class));
    }
}