package com.gatekeeper.apimanagementservice.dto;

import jakarta.validation.constraints.NotNull;

public class RouteStatusRequest {
    @NotNull
    private boolean active;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
