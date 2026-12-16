package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import jakarta.validation.constraints.NotNull;

public class OrganizationStatusRequest {
    @NotNull
    private OrganizationStatus status;

    public OrganizationStatusRequest() {}

    public OrganizationStatusRequest(OrganizationStatus status) {
        this.status = status;
    }

    public OrganizationStatus getStatus() {
        return status;
    }

    public void setStatus(OrganizationStatus status) {
        this.status = status;
    }
}
