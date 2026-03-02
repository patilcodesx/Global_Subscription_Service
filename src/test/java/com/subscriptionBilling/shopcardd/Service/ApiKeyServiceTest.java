package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ApiKeyRepository apiKeyRepository;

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
                .thenReturn("encodedKey");

        when(apiKeyRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String plainKey = apiKeyService.createApiKey(project);

        assertNotNull(plainKey);
        assertTrue(plainKey.startsWith("sk_"));

        verify(passwordEncoder, times(1))
                .encode(any());

        verify(apiKeyRepository, times(1))
                .save(any(ApiKey.class));
    }

    /* =========================================================
       ROTATE API KEY - OLD KEY EXISTS
       ========================================================= */

    @Test
    void rotateApiKey_oldKeyExists() {

        Project project = new Project();
        project.setId(1L);

        ApiKey oldKey = new ApiKey();
        oldKey.setActive(true);

        when(apiKeyRepository.findByProjectAndActiveTrue(project))
                .thenReturn(Optional.of(oldKey));

        when(passwordEncoder.encode(any()))
                .thenReturn("encodedNewKey");

        when(apiKeyRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String newKey = apiKeyService.rotateApiKey(project);

        assertNotNull(newKey);
        assertTrue(newKey.startsWith("sk_"));
        assertFalse(oldKey.isActive());

        verify(apiKeyRepository, atLeastOnce())
                .save(any(ApiKey.class));
    }

    /* =========================================================
       ROTATE API KEY - NO OLD KEY
       ========================================================= */

    @Test
    void rotateApiKey_noOldKey() {

        Project project = new Project();
        project.setId(1L);

        when(apiKeyRepository.findByProjectAndActiveTrue(project))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(any()))
                .thenReturn("encodedNewKey");

        when(apiKeyRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        String newKey = apiKeyService.rotateApiKey(project);

        assertNotNull(newKey);
        assertTrue(newKey.startsWith("sk_"));

        verify(apiKeyRepository, times(1))
                .save(any(ApiKey.class));
    }
}