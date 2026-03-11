package com.subscriptionBilling.shopcardd.Dtos.response;

import lombok.Data;

@Data
public class ApiCredentialsResponse {

    private String apiKey;
    private String appId;
    private String secretKey;
}