package com.gatekeeper.smartgatewayservice.controller;

import com.gatekeeper.smartgatewayservice.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthController {
    private final String appName;
    private final String appDescription;

    public HealthController(@Value("${info.app.name}") String name, @Value("${info.app.description}") String description) {
        this.appName = name;
        this.appDescription = description;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(new HealthResponse(appName, appDescription, "UP"));
    }
}
