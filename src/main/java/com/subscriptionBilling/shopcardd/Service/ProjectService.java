package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateProjectRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.UpdateProjectProfileRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.ApiCredentialsResponse;
import com.subscriptionBilling.shopcardd.Dtos.response.ProjectResponse;
import com.subscriptionBilling.shopcardd.Dtos.response.UpdateProjectProfileResponse;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.tenant.RequestContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final PasswordEncoder passwordEncoder;
    private final ProjectRepository projectRepository;
    private final ApiKeyService apiKeyService;

    /* =========================================================
       CREATE PROJECT
       ========================================================= */

    public ProjectResponse createProject(CreateProjectRequest request) {

        log.info("[CREATE_PROJECT] Request received");

        String companyName = normalize(request.getCompanyName());
        String projectName = normalize(request.getProjectName());
        String email = normalize(request.getEmail());

        log.debug("[CREATE_PROJECT] Normalized inputs | company={} | project={} | email={}",
                companyName, projectName, email);

        if (projectRepository.existsByCompanyName(companyName)) {
            log.warn("[CREATE_PROJECT] Company name already exists={}", companyName);
            throw new IllegalArgumentException("Company name already exists");
        }

        if (projectRepository.existsByProjectName(projectName)) {
            log.warn("[CREATE_PROJECT] Project name already exists={}", projectName);
            throw new IllegalArgumentException("Project name already exists");
        }

        if (projectRepository.existsByEmail(email)) {
            log.warn("[CREATE_PROJECT] Email already exists={}", email);
            throw new IllegalArgumentException("Email already exists");
        }

        Project project = new Project();
        project.setCompanyName(companyName);
        project.setProjectName(projectName);
        project.setEmail(email);
        project.setPassword(passwordEncoder.encode(request.getPassword()));

        String tenantId = "tenant-" + projectName + "-" + UUID.randomUUID();
        project.setTenantId(tenantId);

        log.debug("[CREATE_PROJECT] Tenant generated tenantId={}", tenantId);

        Project savedProject = projectRepository.save(project);
        log.info("[CREATE_PROJECT] Project saved projectId={}", savedProject.getId());

        ApiCredentialsResponse credentials =
                apiKeyService.createApiKey(savedProject);
        log.info("[CREATE_PROJECT] API key generated for projectId={}", savedProject.getId());
        ProjectResponse response = new ProjectResponse();

        response.setProjectId(savedProject.getId());
        response.setProjectName(savedProject.getProjectName());
        response.setTenantId(savedProject.getTenantId());

        response.setApiKey(credentials.getApiKey());
        response.setAppId(credentials.getAppId());
        response.setSecretKey(credentials.getSecretKey());

        log.info("[CREATE_PROJECT] Completed successfully projectId={}", savedProject.getId());

        return response;
    }

    /* =========================================================
       UPDATE PROJECT PROFILE
       ========================================================= */

    public UpdateProjectProfileResponse updateProjectProfile(
            UpdateProjectProfileRequest request
    ) {

        log.info("[UPDATE_PROFILE] Request received");

        Long projectId = RequestContext.getProjectId();

        if (projectId == null) {
            log.error("[UPDATE_PROFILE] ProjectId missing in RequestContext");
            throw new IllegalStateException("Invalid API key");
        }

        log.debug("[UPDATE_PROFILE] Resolving project projectId={}", projectId);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> {
                    log.error("[UPDATE_PROFILE] Project not found projectId={}", projectId);
                    return new IllegalStateException("Project not found");
                });

        log.debug("[UPDATE_PROFILE] Project loaded projectId={}", project.getId());

        validateCurrentPassword(project, request.getCurrentPassword());
        applyUpdates(project, request);

        Project savedProject = projectRepository.save(project);

        log.info("[UPDATE_PROFILE] Project updated successfully projectId={}",
                savedProject.getId());

        return buildUpdateResponse(savedProject);
    }


    /* =========================================================
       PASSWORD VALIDATION
       ========================================================= */

    private void validateCurrentPassword(Project project, String rawPassword) {

        log.debug("[PASSWORD_CHECK] Validating password for projectId={}", project.getId());

        if (!StringUtils.hasText(rawPassword)) {
            log.warn("[PASSWORD_CHECK] Current password missing projectId={}",
                    project.getId());
            throw new IllegalArgumentException("Current password is required");
        }

        if (!passwordEncoder.matches(rawPassword, project.getPassword())) {
            log.warn("[PASSWORD_CHECK] Invalid password projectId={}", project.getId());
            throw new IllegalArgumentException("Invalid current password");
        }

        log.debug("[PASSWORD_CHECK] Password validated projectId={}", project.getId());
    }

    /* =========================================================
       APPLY PROFILE UPDATES
       ========================================================= */

    private void applyUpdates(Project project, UpdateProjectProfileRequest request) {

        log.debug("[APPLY_UPDATES] Applying updates projectId={}", project.getId());

        if (StringUtils.hasText(request.getCompanyName())) {
            String companyName = normalize(request.getCompanyName());
            log.debug("[APPLY_UPDATES] Updating companyName={}", companyName);
            project.setCompanyName(companyName);
        }

        if (StringUtils.hasText(request.getProjectName())) {
            String projectName = normalize(request.getProjectName());
            log.debug("[APPLY_UPDATES] Checking projectName={}", projectName);

            if (projectRepository.existsByProjectName(projectName)) {
                log.warn("[APPLY_UPDATES] Duplicate projectName={}", projectName);
                throw new IllegalArgumentException("Project name already exists");
            }

            project.setProjectName(projectName);
        }

        if (StringUtils.hasText(request.getEmail())) {
            String email = normalize(request.getEmail());
            log.debug("[APPLY_UPDATES] Checking email={}", email);

            if (projectRepository.existsByEmail(email)) {
                log.warn("[APPLY_UPDATES] Duplicate email={}", email);
                throw new IllegalArgumentException("Email already exists");
            }

            project.setEmail(email);
        }

        if (StringUtils.hasText(request.getNewPassword())) {
            log.debug("[APPLY_UPDATES] Updating password projectId={}", project.getId());
            project.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        log.debug("[APPLY_UPDATES] Updates applied projectId={}", project.getId());
    }

    /* =========================================================
       RESPONSE MAPPING
       ========================================================= */

    private UpdateProjectProfileResponse buildUpdateResponse(Project project) {

        log.debug("[RESPONSE] Building update response projectId={}", project.getId());

        UpdateProjectProfileResponse response = new UpdateProjectProfileResponse();
        response.setProjectId(project.getId());
        response.setCompanyName(project.getCompanyName());
        response.setProjectName(project.getProjectName());
        response.setEmail(project.getEmail());

        return response;
    }

    /* =========================================================
       UTIL
       ========================================================= */

    private String normalize(String value) {
        return value.trim().toLowerCase();
    }
}
