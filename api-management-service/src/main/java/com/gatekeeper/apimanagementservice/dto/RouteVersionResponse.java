package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.RouteConfigurationVersion;

import java.time.LocalDateTime;

public class RouteVersionResponse {
    private Long id;
    private String routeId;
    private Long versionNumber;
    private String changeType;
    private String configurationSnapshot;
    private LocalDateTime createdAt;

    public RouteVersionResponse() {
    }

    public RouteVersionResponse(Long id, String routeId, Long versionNumber, String changeType, String configurationSnapshot, LocalDateTime createdAt) {
        this.id = id;
        this.routeId = routeId;
        this.versionNumber = versionNumber;
        this.changeType = changeType;
        this.configurationSnapshot = configurationSnapshot;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public Long getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Long versionNumber) {
        this.versionNumber = versionNumber;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getConfigurationSnapshot() {
        return configurationSnapshot;
    }

    public void setConfigurationSnapshot(String configurationSnapshot) {
        this.configurationSnapshot = configurationSnapshot;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static RouteVersionResponse from(RouteConfigurationVersion version) {

        return new RouteVersionResponse(version.getId(), version.getRouteId(), version.getVersionNumber(),
                version.getChangeType(), version.getConfigurationSnapshot(), version.getCreatedAt());
    }
}

