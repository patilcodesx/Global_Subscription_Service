package com.subscriptionBilling.shopcardd.Dtos.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class UpdateProjectProfileRequest {

    private String companyName;   // optional
    private String projectName;   // optional
    private String email;         // optional
    private String newPassword;      // optional

    // current password for verification
    @NotBlank
    private String currentPassword;
}
