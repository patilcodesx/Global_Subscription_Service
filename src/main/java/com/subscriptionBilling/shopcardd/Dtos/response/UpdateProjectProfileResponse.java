package com.subscriptionBilling.shopcardd.Dtos.response;



import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProjectProfileResponse {

    private Long projectId;
    private String companyName;
    private String projectName;
    private String email;
}
