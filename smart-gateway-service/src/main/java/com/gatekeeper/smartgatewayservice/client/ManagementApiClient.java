package com.gatekeeper.smartgatewayservice.client;

import com.gatekeeper.smartgatewayservice.dto.GatewayRoute;
import com.gatekeeper.smartgatewayservice.dto.LoginRequest;
import com.gatekeeper.smartgatewayservice.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.util.List;

@Component
public class ManagementApiClient {

    private final RestClient restClient;
    private final String username;
    private final String password;
    private String token;
    private Instant expiresAt;

    public ManagementApiClient(
            @Value("${management.api.base-url}") String baseUrl,
            @Value("${management.api.username}") String username,
            @Value("${management.api.password}") String password) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
        this.username = username;
        this.password = password;
    }

    public List<GatewayRoute> fetchAllRoutes() {
        ensureToken();
        try {
            return requestRoutes();
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 401) {
                // Token might have expired, re-authenticate and retry
                authenticate();
                return requestRoutes();
            } else {
                throw e;
            }
        }
    }

    private synchronized void ensureToken() {
        if (token == null || expiresAt == null || Instant.now().plusSeconds(60).isAfter(expiresAt)) {
                authenticate();
        }
    }

    private synchronized void authenticate() {
        LoginResponse response = restClient.post()
                .uri("/api/auth/login")
                .body(new LoginRequest(username, password))
                .retrieve()
                .body(LoginResponse.class);

        if (response == null || response.getToken() == null || !"GATEWAY_SERVICE".equalsIgnoreCase(response.getRole())) {
            throw new IllegalStateException("Failed to get a valid token from the management API. Response: " + response);
        }

        this.token = response.getToken();
        this.expiresAt = Instant.now().plusSeconds(response.getExpiresIn());
    }

    private List<GatewayRoute> requestRoutes() {
        return restClient.get()
                .uri("/api/gateway/routes")
                .header("Authorization", "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<GatewayRoute>>() {
                });
    }
}
