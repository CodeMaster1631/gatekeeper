package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.HealthResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public HealthResponse getHealth() {
        String status = "DOWN";
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            if (Integer.valueOf(1).equals(result)) {
                status = "UP";
            }
        } catch (Exception e) {
            System.out.println("Database health check failed: " + e.getMessage());
        }
        return new HealthResponse("UP", status, java.time.LocalTime.now());
    }
}
