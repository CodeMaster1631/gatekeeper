package com.gatekeeper.apimanagementservice.dto;

public class TenantAdminResponse {
    private String username;
    private String password;
    private String organizationName;

    public TenantAdminResponse(String username, String password, String organizationName) {
        this.username = username;
        this.password = password;
        this.organizationName = organizationName;

    }

    public TenantAdminResponse() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
}
