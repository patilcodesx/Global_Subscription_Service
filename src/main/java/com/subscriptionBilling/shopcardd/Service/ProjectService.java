package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateProjectRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.ProjectResponse;
import com.subscriptionBilling.shopcardd.Model.core.ApiKey;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.User;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.Repository.UserRepository;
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

        Project project = new Project();
        project.setProjectName(request.getProjectName());

        String tenantId = "tenant-" + request.getProjectName() + "-" + UUID.randomUUID();
        project.setTenantId(tenantId);

        Project savedProject = projectRepository.save(project);
        ApiKey apiKey = apiKeyService.createApiKey(savedProject);


        ProjectResponse response = new ProjectResponse();
        response.setProjectId(savedProject.getId());
        response.setProjectName(savedProject.getProjectName());
        response.setTenantId(savedProject.getTenantId());
        response.setApiKey(apiKey.getKey());


        return response;
    }
}
