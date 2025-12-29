package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateProjectRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.ProjectResponse;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Model.core.User;
import com.subscriptionBilling.shopcardd.Repository.UserRepository;
import com.subscriptionBilling.shopcardd.Service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/register/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final UserRepository userRepository;

    // TEMP: simple testing endpoint
    @PostMapping
    public ProjectResponse createProject(
            @RequestBody CreateProjectRequest request
    ) {

        return projectService.createProject(request);
    }
}
