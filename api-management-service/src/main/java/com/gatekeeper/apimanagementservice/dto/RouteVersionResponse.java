package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.RouteConfigurationVersion;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class RouteVersionResponse {

    private Long id;
    private String routeId;
    private Long versionNumber;
    private String changeType;
    private String configurationSnapshot;
    private LocalDateTime createdAt;

    public static RouteVersionResponse from(RouteConfigurationVersion entity) {
        return new RouteVersionResponse(
                entity.getId(),
                entity.getRouteId(),
                entity.getVersionNumber(),
                entity.getChangeType(),
                entity.getConfigurationSnapshot(),
                entity.getCreatedAt()
        );
    }

}

