package com.gatekeeper.apimanagementservice.dto;

public class LoginResponse {
    private String token;
    private String tokenType;
    private Long expiresIn;
    private String role;
    private Long organizationId;

    public LoginResponse(String token, String tokenType, Long expiresIn, String role, Long organizationId) {
        this.token = token;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.role = role;
        this.organizationId = organizationId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }
}
