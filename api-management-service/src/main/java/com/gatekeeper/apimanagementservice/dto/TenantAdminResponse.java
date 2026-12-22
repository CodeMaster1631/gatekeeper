package com.gatekeeper.apimanagementservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TenantAdminResponse {

    private String username;
    private String password;
    private String organizationName;

}
