package com.gatekeeper.apimanagementservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TenantOrganizationRequest {
    @NotNull
    @Size(max = 100)
    private String name;

    public TenantOrganizationRequest() {}

    public TenantOrganizationRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
