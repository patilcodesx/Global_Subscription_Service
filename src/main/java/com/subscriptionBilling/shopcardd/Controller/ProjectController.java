package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateProjectRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.ProjectResponse;
import com.subscriptionBilling.shopcardd.Service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/register/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;


    // TEMP: simple testing endpoint
    @PostMapping
    public ProjectResponse createProject(
            @Valid @RequestBody CreateProjectRequest request
    ) {
        log.info("Received request to create project. projectName={}",
                request.getProjectName());

        ProjectResponse response = projectService.createProject(request);

        log.info("Project created successfully. projectId={}",
                response.getProjectId());

        return response;
    }
}
