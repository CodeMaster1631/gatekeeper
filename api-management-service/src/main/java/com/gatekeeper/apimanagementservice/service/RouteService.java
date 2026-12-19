package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.HeaderRuleRequest;
import com.gatekeeper.apimanagementservice.dto.RouteRequest;
import com.gatekeeper.apimanagementservice.dto.RouteResponse;
import com.gatekeeper.apimanagementservice.dto.RouteStatusRequest;
import com.gatekeeper.apimanagementservice.entity.ApiRoute;
import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.RouteHeaderRule;
import com.gatekeeper.apimanagementservice.exception.ApiException;
import com.gatekeeper.apimanagementservice.repo.ApiRouteRepo;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RouteService {
    private final TenantContext tenantContext;
    private final ApiRouteRepo apiRouteRepo;

    public RouteService(TenantContext tenantContext, ApiRouteRepo apiRouteRepo) {
        this.tenantContext = tenantContext;
        this.apiRouteRepo = apiRouteRepo;
    }

    @Transactional
    public RouteResponse createRoute(RouteRequest routeRequest) {
        Organization organization = tenantContext.getOrganization();

        validate(routeRequest, organization);

        if (apiRouteRepo.existsByOrganizationIdAndRouteId(organization.getId(), routeRequest.getRouteId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Route with the same routeId already exists for this organization");
        }

        ApiRoute apiRoute = new ApiRoute();
        apiRoute.setOrganization(organization);
        apiRoute.setConfigurationVersion(1L);
        apiRoute.setCreatedAt(LocalDateTime.now());
        apply(apiRoute, routeRequest);
        apiRouteRepo.save(apiRoute);

        return RouteResponse.from(apiRoute);
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> findAllForTenant() {
        Organization organization = tenantContext.getOrganization();
        List<ApiRoute> routes = apiRouteRepo.findAllByOrganizationId(organization.getId());
        return toResponses(routes);
    }

    @Transactional(readOnly = true)
    public RouteResponse findById(Long routeId) {
        Organization organization = tenantContext.getOrganization();
        return RouteResponse.from(getOwnedRoute(routeId, organization.getId()));
    }

    @Transactional
    public RouteResponse updateRoute(Long routeId, RouteRequest routeRequest) {
        Organization organization = tenantContext.getOrganization();
        ApiRoute apiRoute = getOwnedRoute(routeId, organization.getId());

        if (routeRequest.getRouteId().equals(apiRoute.getRouteId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Route with the same routeId already exists for this organization");
        }

        validate(routeRequest, organization);

        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apply(apiRoute, routeRequest);
        apiRouteRepo.save(apiRoute);

        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public RouteResponse changeStatus(Long id, RouteStatusRequest request) {
        Organization organization = tenantContext.getOrganization();
        ApiRoute apiRoute = getOwnedRoute(id, organization.getId());

        apiRoute.setActive(request.isActive());
        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apiRoute.setUpdatedAt(LocalDateTime.now());
        apiRouteRepo.save(apiRoute);

        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public void delete(Long routeId) {
        Organization organization = tenantContext.getOrganization();
        ApiRoute apiRoute = getOwnedRoute(routeId, organization.getId());
        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apiRoute.setUpdatedAt(LocalDateTime.now());

        apiRouteRepo.delete(apiRoute);
    }

    private ApiRoute getOwnedRoute(Long routeId, Long organizationId) {
        return apiRouteRepo.findByIdAndOrganizationId(routeId, organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Route not found"));
    }

    public List<RouteResponse> toResponses(List<ApiRoute> routes) {
        return routes.stream()
                .map(RouteResponse::from)
                .toList();
    }

    private void apply(ApiRoute apiRoute, RouteRequest routeRequest) {
        apiRoute.setRouteId(routeRequest.getRouteId());
        apiRoute.setName(routeRequest.getName());
        apiRoute.setPathPattern(routeRequest.getPathPattern());
        apiRoute.setTargetBaseUrl(routeRequest.getTargetBaseUrl());
        apiRoute.setTargetPathPrefix(routeRequest.getTargetPathPrefix());
        apiRoute.setRequestsPerMinute(routeRequest.getRequestsPerMinute());
        apiRoute.setResponseTimeoutMs(routeRequest.getResponseTimeoutMs());
        apiRoute.setIdempotencyEnabled(routeRequest.isIdempotencyEnabled());
        apiRoute.setActive(routeRequest.isActive());
        apiRoute.setAllowedMethods(normalizeMethods(routeRequest.getAllowedMethods()));
        apiRoute.setUpdatedAt(LocalDateTime.now());

        apiRoute.getHeaderRules().clear();
        for (HeaderRuleRequest ruleRequest : routeRequest.getHeaderRules()) {
            RouteHeaderRule rule = new RouteHeaderRule();
            rule.setRoute(apiRoute);
            rule.setDirection(ruleRequest.getDirection());
            rule.setAction(ruleRequest.getAction());
            rule.setHeaderName(ruleRequest.getHeaderName());
            rule.setHeaderValue(ruleRequest.getHeaderValue());
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            apiRoute.getHeaderRules().add(rule);
        }
    }

    private void validate(RouteRequest routeRequest, Organization organization) {
        String tenantPrefix = "/" + organization.getSlug() + "/";

        if (!routeRequest.getPathPattern().startsWith(tenantPrefix)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Path pattern must start with the prefix: " + tenantPrefix);
        }

        if (!routeRequest.getTargetPathPrefix().startsWith("/")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Target path prefix must start with '/'");
        }

        try {
            URI uri = URI.create(routeRequest.getTargetBaseUrl());
            if (!uri.getScheme().equalsIgnoreCase("http") && !uri.getScheme().equalsIgnoreCase("https")) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid target base URL");
        }

        normalizeMethods(routeRequest.getAllowedMethods());
        
        for (HeaderRuleRequest rule : routeRequest.getHeaderRules()) {
            String direction = rule.getDirection();
            String action = rule.getAction();

            if (!"request".equalsIgnoreCase(direction) && !"response".equalsIgnoreCase(direction)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid header rule direction: " + direction);
            }

            if (!"add".equalsIgnoreCase(action) && !"remove".equalsIgnoreCase(action)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid header rule action: " + action);
            }

            if ("add".equalsIgnoreCase(action) && (rule.getHeaderValue() == null || rule.getHeaderValue().isEmpty())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Header value must be provided for remove action");
            }
        }
    }

    private Set<String> normalizeMethods(Set<String> allowedMethods) {
        Set<String> normalized = new HashSet<>();

        for (String method : allowedMethods) {
            String value = method.trim().toUpperCase();
            try {
                HttpMethod.valueOf(value);
            } catch (IllegalArgumentException e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid HTTP method: " + method);
            }
            normalized.add(value);
        }

        return normalized;
    }
}
