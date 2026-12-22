package com.gatekeeper.apimanagementservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RouteStatusRequest {

    @NotNull
    private boolean active;

}
