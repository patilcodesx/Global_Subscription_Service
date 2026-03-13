
package com.subscriptionBilling.shopcardd.security;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import com.subscriptionBilling.shopcardd.security.crypto.EncryptionService;
import com.subscriptionBilling.shopcardd.security.crypto.SignatureService;
import com.subscriptionBilling.shopcardd.security.wrapper.CachedBodyHttpServletRequest;
import com.subscriptionBilling.shopcardd.tenant.RequestContext;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Collections;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyRepository apiKeyRepository;
    private final PasswordEncoder passwordEncoder;
    private final EncryptionService encryptionService;
    private final SignatureService signatureService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        return path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/register/projects");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        CachedBodyHttpServletRequest wrappedRequest =
                new CachedBodyHttpServletRequest(request);

        try {

            log.info("------ API AUTH START ------");

            String authHeader = wrappedRequest.getHeader("Authorization");
            String appId = wrappedRequest.getHeader("X-App-Id");
            String timestamp = wrappedRequest.getHeader("X-Timestamp");
            String clientSignature = wrappedRequest.getHeader("X-Signature");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                unauthorized(response, "Missing API key");
                return;
            }

            String apiKeyValue = authHeader.substring(7);

            if (appId == null || timestamp == null || clientSignature == null) {
                unauthorized(response, "Missing security headers");
                return;
            }

            Optional<ApiKey> apiKeyOpt =
                    apiKeyRepository.findByAppIdAndActiveTrue(appId);

            if (apiKeyOpt.isEmpty()) {
                unauthorized(response, "Invalid AppId");
                return;
            }

            ApiKey apiKey = apiKeyOpt.get();

            if (!passwordEncoder.matches(apiKeyValue, apiKey.getKeyHash())) {
                unauthorized(response, "Invalid API key");
                return;
            }

            log.info("API Key validated");

            long requestTime = Long.parseLong(timestamp);
            long currentTime = Instant.now().getEpochSecond();

            if (Math.abs(currentTime - requestTime) > 300) {
                unauthorized(response, "Timestamp expired");
                return;
            }

            log.info("Timestamp validated");

            String secretKey =
                    encryptionService.decrypt(apiKey.getSecretKeyEncrypted());

            String body = wrappedRequest.getBody();

            String payload =
                    timestamp
                            + wrappedRequest.getMethod()
                            + wrappedRequest.getRequestURI()
                            + body;

            String serverSignature =
                    signatureService.generateSignature(payload, secretKey);

            boolean validSignature =
                    MessageDigest.isEqual(
                            serverSignature.getBytes(),
                            clientSignature.getBytes()
                    );

            if (!validSignature) {
                unauthorized(response, "Invalid signature");
                return;
            }

            log.info("Signature verified successfully");

            // SPRING SECURITY AUTHENTICATION SET
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            apiKey.getAppId(),
                            null,
                            Collections.emptyList()
                    );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            String tenantId = apiKey.getProject().getTenantId();
            Long projectId = apiKey.getProject().getId();

            TenantContext.setTenantId(tenantId);
            RequestContext.setProjectId(projectId);

            log.info("Authenticated tenant={} projectId={}", tenantId, projectId);

            try {
                filterChain.doFilter(wrappedRequest, response);
            } finally {
                TenantContext.clear();
                RequestContext.clear();
            }

        } catch (Exception ex) {

            log.error("API authentication failed", ex);

            unauthorized(response, "Authentication failed");
        }
    }

    private void unauthorized(HttpServletResponse response, String message)
            throws IOException {

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.getWriter().write(message);
    }
}

