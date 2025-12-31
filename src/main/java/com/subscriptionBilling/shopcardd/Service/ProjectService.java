package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateProjectRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.ProjectResponse;
import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ApiKeyService apiKeyService;

    public ProjectResponse createProject(CreateProjectRequest request) {

        // ✅ Normalize input
        String companyName = request.getCompanyName().trim().toLowerCase();
        String projectName = request.getProjectName().trim().toLowerCase();
        String email = request.getEmail().trim().toLowerCase();

        // ✅ Uniqueness checks (use normalized values)
        if (projectRepository.existsByCompanyName(companyName)) {
            throw new IllegalArgumentException("Company name already exists");
        }

        if (projectRepository.existsByProjectName(projectName)) {
            throw new IllegalArgumentException("Project name already exists");
        }

        if (projectRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        log.info("Starting project creation. projectName={}", projectName);

        // ✅ Create Project entity
        Project project = new Project();
        project.setCompanyName(companyName);
        project.setProjectName(projectName);
        project.setEmail(email);

        // ⚠️ TEMP ONLY — hash password later
        project.setPassword(request.getPassword());

        String tenantId = "tenant-" + projectName + "-" + UUID.randomUUID();
        project.setTenantId(tenantId);

        log.debug("Generated tenantId={}", tenantId);

        // ✅ Save Project
        Project savedProject = projectRepository.save(project);
        log.info("Project saved in DB. projectId={}", savedProject.getId());

        // ✅ Create API Key
        ApiKey apiKey = apiKeyService.createApiKey(savedProject);

        // ✅ Prepare response
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(savedProject.getId());
        response.setProjectName(savedProject.getProjectName());
        response.setTenantId(savedProject.getTenantId());
        response.setApiKey(apiKey.getKey());

        log.info("Project creation completed successfully. projectId={}",
                savedProject.getId());

        return response;
    }
}
