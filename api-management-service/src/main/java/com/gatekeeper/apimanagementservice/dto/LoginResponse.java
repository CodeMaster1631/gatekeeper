package com.gatekeeper.apimanagementservice.dto;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String tokenType;
    private Long expiresIn;
    private String role;
    private Long organizationId;
}
