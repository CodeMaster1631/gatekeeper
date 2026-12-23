package com.gatekeeper.smartgatewayservice.dto;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class HealthResponse {

    private String name;
    private String description;
    private String status;

}
