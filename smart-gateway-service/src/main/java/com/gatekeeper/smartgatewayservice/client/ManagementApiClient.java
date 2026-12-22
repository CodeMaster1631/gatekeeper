package com.gatekeeper.smartgatewayservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ManagementApiClient {

    private final RestClient restClient;
    private final String username;
    private final String password;

    public ManagementApiClient(
            @Value("${management.api.base-url}") String baseUrl,
            @Value("${management.api.username}") String username,
            @Value("${management.api.password}") String password) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.username = username;
        this.password = password;
    }

}
