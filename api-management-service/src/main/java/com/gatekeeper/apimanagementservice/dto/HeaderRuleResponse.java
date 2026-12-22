package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.RouteHeaderRule;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class HeaderRuleResponse {

    private Long id;
    private String direction;
    private String action;
    private String headerName;
    private String headerValue;

    public static HeaderRuleResponse from(RouteHeaderRule headerRule) {
        return new HeaderRuleResponse(
                headerRule.getId(),
                headerRule.getDirection(),
                headerRule.getAction(),
                headerRule.getHeaderName(),
                headerRule.getHeaderValue()
        );
    }

}
