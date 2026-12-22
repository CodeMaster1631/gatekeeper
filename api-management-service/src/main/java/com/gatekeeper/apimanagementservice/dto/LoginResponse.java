package com.gatekeeper.apimanagementservice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class LoginResponse {

    private String token;
    private String tokenType;
    private Long expiresIn;
    private String role;
    private Long organizationId;

}