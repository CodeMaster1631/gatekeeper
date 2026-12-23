package com.gatekeeper.smartgatewayservice.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class HeaderRule {
    private Long id;
    private String direction;
    private String action;
    private String headerName;
    private String headerValue;
}
