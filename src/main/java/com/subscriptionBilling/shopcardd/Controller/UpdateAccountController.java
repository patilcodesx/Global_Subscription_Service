package com.subscriptionBilling.shopcardd.Controller;

import com.subscriptionBilling.shopcardd.Dtos.request.UpdateProjectProfileRequest;
import com.subscriptionBilling.shopcardd.Dtos.response.UpdateProjectProfileResponse;
import com.subscriptionBilling.shopcardd.Service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class UpdateAccountController {

    private final ProjectService projectService;

    @PutMapping("/profile")
    public ResponseEntity<UpdateProjectProfileResponse> updateProfile(
            @Valid @RequestBody UpdateProjectProfileRequest request
    ) {

        log.info("Received profile update request");
        log.debug("Update request payload received");

        UpdateProjectProfileResponse response =
                projectService.updateProjectProfile(request);

        log.info("Profile updated successfully for projectId={}", response.getProjectId());

        return ResponseEntity.ok(response);
    }
}
