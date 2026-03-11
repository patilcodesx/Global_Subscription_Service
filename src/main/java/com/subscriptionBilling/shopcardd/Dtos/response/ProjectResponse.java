package com.subscriptionBilling.shopcardd.Dtos.response;



import lombok.Data;

@Data
public class ProjectResponse {
    private Long projectId;
    private String projectName;
    private String tenantId;
    private String apiKey;
    private String appId;
    private String secretKey;
}
