package com.subscriptionBilling.shopcardd.Service;

import com.subscriptionBilling.shopcardd.Dtos.request.CreateProjectRequest;
import com.subscriptionBilling.shopcardd.Dtos.request.UpdateProjectProfileRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.ApiCredentialsResponse;
import com.subscriptionBilling.shopcardd.Model.core.Project;
import com.subscriptionBilling.shopcardd.Repository.ProjectRepository;
import com.subscriptionBilling.shopcardd.tenant.RequestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ApiKeyService apiKeyService;

    @InjectMocks
    private ProjectService projectService;

    private CreateProjectRequest createRequest;

    @BeforeEach
    void setup() {

        createRequest = new CreateProjectRequest();

        createRequest.setCompanyName("TestCompany");
        createRequest.setProjectName("TestProject");
        createRequest.setEmail("test@gmail.com");
        createRequest.setPassword("password123");
    }

    /* =========================================================
       CREATE PROJECT TESTS
       ========================================================= */

    @Test
    void createProject_success() {

        when(projectRepository.existsByCompanyName(any())).thenReturn(false);
        when(projectRepository.existsByProjectName(any())).thenReturn(false);
        when(projectRepository.existsByEmail(any())).thenReturn(false);

        when(passwordEncoder.encode(any())).thenReturn("encodedPass");

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setProjectName("testproject");
        savedProject.setTenantId("tenant-test");

        when(projectRepository.save(any())).thenReturn(savedProject);

        ApiCredentialsResponse credentials = new ApiCredentialsResponse();
        credentials.setApiKey("API-123");
        credentials.setAppId("app-123");
        credentials.setSecretKey("sec-123");

        when(apiKeyService.createApiKey(any()))
                .thenReturn(credentials);

        var response = projectService.createProject(createRequest);

        assertNotNull(response);
        assertEquals(1L, response.getProjectId());
        assertEquals("API-123", response.getApiKey());

        verify(projectRepository, times(1)).save(any());
        verify(apiKeyService, times(1)).createApiKey(any());
    }

    @Test
    void createProject_returnsAllCredentials() {

        when(projectRepository.existsByCompanyName(any())).thenReturn(false);
        when(projectRepository.existsByProjectName(any())).thenReturn(false);
        when(projectRepository.existsByEmail(any())).thenReturn(false);

        when(passwordEncoder.encode(any())).thenReturn("encodedPass");

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setProjectName("testproject");
        savedProject.setTenantId("tenant-test");

        when(projectRepository.save(any())).thenReturn(savedProject);

        ApiCredentialsResponse credentials = new ApiCredentialsResponse();
        credentials.setApiKey("sk_test");
        credentials.setAppId("app_test");
        credentials.setSecretKey("sec_test");

        when(apiKeyService.createApiKey(any())).thenReturn(credentials);

        var response = projectService.createProject(createRequest);

        assertEquals("sk_test", response.getApiKey());
        assertEquals("app_test", response.getAppId());
        assertEquals("sec_test", response.getSecretKey());
    }

    @Test
    void createProject_generatesTenantId() {

        when(projectRepository.existsByCompanyName(any())).thenReturn(false);
        when(projectRepository.existsByProjectName(any())).thenReturn(false);
        when(projectRepository.existsByEmail(any())).thenReturn(false);

        when(passwordEncoder.encode(any())).thenReturn("encodedPass");

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setProjectName("testproject");
        savedProject.setTenantId("tenant-testproject-123");

        when(projectRepository.save(any())).thenReturn(savedProject);

        ApiCredentialsResponse credentials = new ApiCredentialsResponse();
        credentials.setApiKey("sk_test");

        when(apiKeyService.createApiKey(any())).thenReturn(credentials);

        var response = projectService.createProject(createRequest);

        assertTrue(response.getTenantId().startsWith("tenant-"));
    }

    @Test
    void createProject_normalizesInput() {

        createRequest.setCompanyName("  TestCompany  ");
        createRequest.setProjectName("  TestProject  ");
        createRequest.setEmail("  TEST@MAIL.COM  ");

        when(projectRepository.existsByCompanyName(any())).thenReturn(false);
        when(projectRepository.existsByProjectName(any())).thenReturn(false);
        when(projectRepository.existsByEmail(any())).thenReturn(false);

        when(passwordEncoder.encode(any())).thenReturn("encodedPass");

        Project savedProject = new Project();
        savedProject.setId(1L);
        savedProject.setProjectName("testproject");
        savedProject.setTenantId("tenant-test");

        when(projectRepository.save(any())).thenReturn(savedProject);

        ApiCredentialsResponse credentials = new ApiCredentialsResponse();
        credentials.setApiKey("sk_test");

        when(apiKeyService.createApiKey(any())).thenReturn(credentials);

        var response = projectService.createProject(createRequest);

        assertEquals("testproject", response.getProjectName());
    }

    @Test
    void createProject_companyAlreadyExists() {

        when(projectRepository.existsByCompanyName(any()))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(createRequest));
    }

    @Test
    void createProject_projectNameAlreadyExists() {

        when(projectRepository.existsByCompanyName(any()))
                .thenReturn(false);

        when(projectRepository.existsByProjectName(any()))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(createRequest));
    }

    @Test
    void createProject_duplicateEmail() {

        when(projectRepository.existsByCompanyName(any()))
                .thenReturn(false);

        when(projectRepository.existsByProjectName(any()))
                .thenReturn(false);

        when(projectRepository.existsByEmail(any()))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(createRequest));
    }

    /* =========================================================
       UPDATE PROFILE TESTS
       ========================================================= */

    @Test
    void updateProfile_projectIdNull() {

        UpdateProjectProfileRequest request = new UpdateProjectProfileRequest();

        try (MockedStatic<RequestContext> mocked =
                     mockStatic(RequestContext.class)) {

            mocked.when(RequestContext::getProjectId)
                    .thenReturn(null);

            assertThrows(IllegalStateException.class,
                    () -> projectService.updateProjectProfile(request));
        }
    }

    @Test
    void updateProfile_projectNotFound() {

        UpdateProjectProfileRequest request = new UpdateProjectProfileRequest();
        request.setCurrentPassword("password123");

        try (MockedStatic<RequestContext> mocked =
                     mockStatic(RequestContext.class)) {

            mocked.when(RequestContext::getProjectId)
                    .thenReturn(1L);

            when(projectRepository.findById(1L))
                    .thenReturn(Optional.empty());

            assertThrows(IllegalStateException.class,
                    () -> projectService.updateProjectProfile(request));
        }
    }

    @Test
    void updateProfile_invalidCurrentPassword() {

        UpdateProjectProfileRequest request = new UpdateProjectProfileRequest();
        request.setCurrentPassword("wrongPass");

        Project project = new Project();
        project.setId(1L);
        project.setPassword("encodedPass");

        try (MockedStatic<RequestContext> mocked =
                     mockStatic(RequestContext.class)) {

            mocked.when(RequestContext::getProjectId)
                    .thenReturn(1L);

            when(projectRepository.findById(1L))
                    .thenReturn(Optional.of(project));

            when(passwordEncoder.matches(any(), any()))
                    .thenReturn(false);

            assertThrows(IllegalArgumentException.class,
                    () -> projectService.updateProjectProfile(request));
        }
    }

    @Test
    void updateProfile_success() {

        UpdateProjectProfileRequest request = new UpdateProjectProfileRequest();
        request.setCurrentPassword("password123");
        request.setCompanyName("NewCompany");
        request.setEmail("new@email.com");
        request.setNewPassword("newPass123");

        Project project = new Project();
        project.setId(1L);
        project.setPassword("encodedOldPass");

        try (MockedStatic<RequestContext> mocked =
                     mockStatic(RequestContext.class)) {

            mocked.when(RequestContext::getProjectId)
                    .thenReturn(1L);

            when(projectRepository.findById(1L))
                    .thenReturn(Optional.of(project));

            when(passwordEncoder.matches(any(), any()))
                    .thenReturn(true);

            when(projectRepository.existsByEmail(any()))
                    .thenReturn(false);

            when(passwordEncoder.encode(any()))
                    .thenReturn("encodedNewPass");

            when(projectRepository.save(any()))
                    .thenReturn(project);

            var response = projectService.updateProjectProfile(request);

            assertNotNull(response);
            assertEquals("newcompany", response.getCompanyName());
        }
    }
}