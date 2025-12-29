package com.subscriptionBilling.shopcardd.Dtos.request;


import lombok.Data;

@Data
public class CreateProjectRequest {
    private String companyName;
    private String email;
    private String password;
    private String projectName;

}
