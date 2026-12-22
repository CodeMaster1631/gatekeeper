package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.HealthResponse;
import com.gatekeeper.apimanagementservice.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor

@Service
public class HealthService {
    private final JdbcTemplate jdbcTemplate;

    public HealthResponse getHealth() {
        int status = 0;

        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (Integer.valueOf(1).equals(result)) {
                status = 1;
            }
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Database connection failed: " + e.getMessage());
        }

        String dbStatus = (status == 1) ? "UP" : "DOWN";

        return new HealthResponse("UP", dbStatus, java.time.LocalTime.now());
    }
}
