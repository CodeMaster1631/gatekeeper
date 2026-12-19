package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.RouteHeaderRule;

public class HeaderRuleResponse {
    private Long id;
    private String direction;
    private String action;
    private String headerName;
    private String headerValue;

    public HeaderRuleResponse() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getHeaderName() {
        return headerName;
    }

    public void setHeaderName(String headerName) {
        this.headerName = headerName;
    }

    public String getHeaderValue() {
        return headerValue;
    }

    public void setHeaderValue(String headerValue) {
        this.headerValue = headerValue;
    }

    public static HeaderRuleResponse from(RouteHeaderRule headerRule) {
        HeaderRuleResponse response = new HeaderRuleResponse();
        response.setId(headerRule.getId());
        response.setDirection(headerRule.getDirection());
        response.setAction(headerRule.getAction());
        response.setHeaderName(headerRule.getHeaderName());
        response.setHeaderValue(headerRule.getHeaderValue());
        return response;
    }
}
