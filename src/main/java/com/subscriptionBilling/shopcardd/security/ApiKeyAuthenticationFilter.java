
package com.subscriptionBilling.shopcardd.security;

import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Repository.ApiKeyRepository;
import com.subscriptionBilling.shopcardd.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import com.subscriptionBilling.shopcardd.tenant.RequestContext;


@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyRepository apiKeyRepository;

    private final PasswordEncoder passwordEncoder;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI();

        return path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/webjars/")
                || path.startsWith("/register/projects")
                || path.startsWith("/api-keys/rotate");
    }


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }

        String apiKeyValue = authHeader.substring(7);

        ApiKey apiKey = apiKeyRepository.findByActiveTrue()
                .stream()
                .filter(k ->
                        passwordEncoder.matches(
                                apiKeyValue,
                                k.getKeyHash()
                        )
                )
                .findFirst()
                .orElse(null);

        if (apiKey == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return;
        }

        String tenantId = apiKey.getProject().getTenantId();
        Long projectId = apiKey.getProject().getId();

        TenantContext.setTenantId(tenantId);
        RequestContext.setProjectId(projectId);

        log.info("API KEY OK | tenant={} | projectId={}", tenantId, projectId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
            RequestContext.clear();
        }
    }
}
