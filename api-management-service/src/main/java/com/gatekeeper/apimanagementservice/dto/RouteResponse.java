package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.ApiRoute;
import com.gatekeeper.apimanagementservice.entity.RouteHeaderRule;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class RouteResponse {
    private Long id;
    private Long organizationId;
    private String routeId;
    private String name;
    private String pathPattern;
    private String targetBaseUrl;
    private String targetPathPrefix;
    private Integer requestsPerMinute;
    private Integer responseTimeoutMs;
    private boolean idempotencyEnabled;
    private boolean active;
    private Long configurationVersion;
    private Set<String> allowedMethods;
    private List<HeaderRuleResponse> headerRules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RouteResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public String getRouteId() {
        return routeId;
    }

    public void setRouteId(String routeId) {
        this.routeId = routeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPathPattern() {
        return pathPattern;
    }

    public void setPathPattern(String pathPattern) {
        this.pathPattern = pathPattern;
    }

    public String getTargetBaseUrl() {
        return targetBaseUrl;
    }

    public void setTargetBaseUrl(String targetBaseUrl) {
        this.targetBaseUrl = targetBaseUrl;
    }

    public String getTargetPathPrefix() {
        return targetPathPrefix;
    }

    public void setTargetPathPrefix(String targetPathPrefix) {
        this.targetPathPrefix = targetPathPrefix;
    }

    public Integer getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public void setRequestsPerMinute(Integer requestsPerMinute) {
        this.requestsPerMinute = requestsPerMinute;
    }

    public Integer getResponseTimeoutMs() {
        return responseTimeoutMs;
    }

    public void setResponseTimeoutMs(Integer responseTimeoutMs) {
        this.responseTimeoutMs = responseTimeoutMs;
    }

    public boolean isIdempotencyEnabled() {
        return idempotencyEnabled;
    }

    public void setIdempotencyEnabled(boolean idempotencyEnabled) {
        this.idempotencyEnabled = idempotencyEnabled;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getConfigurationVersion() {
        return configurationVersion;
    }

    public void setConfigurationVersion(Long configurationVersion) {
        this.configurationVersion = configurationVersion;
    }

    public Set<String> getAllowedMethods() {
        return allowedMethods;
    }

    public void setAllowedMethods(Set<String> allowedMethods) {
        this.allowedMethods = allowedMethods;
    }

    public List<HeaderRuleResponse> getHeaderRules() {
        return headerRules;
    }

    public void setHeaderRules(List<HeaderRuleResponse> headerRules) {
        this.headerRules = headerRules;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public static RouteResponse from(ApiRoute route) {
        List<HeaderRuleResponse> rules = new ArrayList<>();
        for (RouteHeaderRule headerRule : route.getHeaderRules()) {
            rules.add(HeaderRuleResponse.from(headerRule));
        }

        RouteResponse response = new RouteResponse();
        response.setId(route.getId());
        response.setOrganizationId(route.getOrganization().getId());
        response.setRouteId(route.getRouteId());
        response.setName(route.getName());
        response.setPathPattern(route.getPathPattern());
        response.setTargetBaseUrl(route.getTargetBaseUrl());
        response.setTargetPathPrefix(route.getTargetPathPrefix());
        response.setRequestsPerMinute(route.getRequestsPerMinute());
        response.setResponseTimeoutMs(route.getResponseTimeoutMs());
        response.setIdempotencyEnabled(route.isIdempotencyEnabled());
        response.setActive(route.isActive());
        response.setConfigurationVersion(route.getConfigurationVersion());
        response.setAllowedMethods(route.getAllowedMethods());
        response.setHeaderRules(rules);
        response.setUpdatedAt(route.getUpdatedAt());
        return response;
    }
}
