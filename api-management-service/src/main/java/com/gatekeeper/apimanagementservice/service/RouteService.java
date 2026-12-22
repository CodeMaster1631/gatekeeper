package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.*;
import com.gatekeeper.apimanagementservice.entity.*;
import com.gatekeeper.apimanagementservice.event.GatewayConfigurationChangeEvent;
import com.gatekeeper.apimanagementservice.event.GatewayConfigurationEventService;
import com.gatekeeper.apimanagementservice.exception.ApiException;
import com.gatekeeper.apimanagementservice.repo.ApiRouteRepo;
import com.gatekeeper.apimanagementservice.repo.ControlPlaneAuditRecordRepo;
import com.gatekeeper.apimanagementservice.repo.RouteConfigVersionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor

@Service
public class RouteService {
    private final TenantContext tenantContext;
    private final ApiRouteRepo apiRouteRepo;
    private final RouteConfigVersionRepo versionRepo;
    private final ObjectMapper objectMapper;
    private final AuditService auditService;
    private final ControlPlaneAuditRecordRepo auditRecordRepository;
    private final GatewayConfigurationEventService gatewayConfigurationEventService;

    @Transactional
    public RouteResponse createRoute(RouteRequest routeRequest) {
        long startedAt = System.nanoTime();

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

        saveVersion(apiRoute, "CREATE");

        auditService.record(organization, "CREATE_ROUTE",
                "API_ROUTE", apiRoute.getRouteId(), startedAt,
                "Route configuration version 1 created");

        gatewayConfigurationEventService.publish("CREATED", organization.getId(), apiRoute.getRouteId(), apiRoute.getConfigurationVersion());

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
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();
        ApiRoute apiRoute = getOwnedRoute(routeId, organization.getId());

        if (routeRequest.getRouteId().equals(apiRoute.getRouteId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Route with the same routeId already exists for this organization");
        }

        validate(routeRequest, organization);

        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apply(apiRoute, routeRequest);
        apiRouteRepo.save(apiRoute);

        saveVersion(apiRoute, "UPDATE");

        auditService.record(organization, "UPDATE_ROUTE", "API_ROUTE",
                apiRoute.getRouteId(), startedAt, "Route configuration version " +
                        apiRoute.getConfigurationVersion() + " created");

        gatewayConfigurationEventService.publish("UPDATED", organization.getId(), apiRoute.getRouteId(), apiRoute.getConfigurationVersion());

        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public RouteResponse changeStatus(Long id, RouteStatusRequest request) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();
        ApiRoute apiRoute = getOwnedRoute(id, organization.getId());

        apiRoute.setActive(request.isActive());
        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apiRoute.setUpdatedAt(LocalDateTime.now());
        apiRouteRepo.save(apiRoute);

        String changeType = request.isActive() ? "ACTIVATED" : "DEACTIVATED";
        String action = request.isActive() ? "ACTIVATE_ROUTE" : "DEACTIVATE_ROUTE";

        saveVersion(apiRoute, changeType);

        auditService.record(organization, action, "API_ROUTE", apiRoute.getRouteId(), startedAt,
                "Route configuration version " + apiRoute.getConfigurationVersion() + " created");

        gatewayConfigurationEventService.publish(changeType, organization.getId(), apiRoute.getRouteId(), apiRoute.getConfigurationVersion());

        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public void delete(Long routeId) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();
        ApiRoute apiRoute = getOwnedRoute(routeId, organization.getId());
        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apiRoute.setUpdatedAt(LocalDateTime.now());

        saveVersion(apiRoute, "DELETED");


        auditService.record(organization, "DELETE_ROUTE", "API_ROUTE", apiRoute.getRouteId(), startedAt,
                "Final configuration saved as version " + apiRoute.getConfigurationVersion());

        gatewayConfigurationEventService.publish("DELETED", organization.getId(), apiRoute.getRouteId(), apiRoute.getConfigurationVersion());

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

    // Gateway-specific method to retrieve all active routes for the gateway

    @Transactional(readOnly = true)
    public List<RouteResponse> findAllActiveForGateway() {
        List<ApiRoute> activeRoutes = apiRouteRepo.findAllByActiveTrueAndOrganizationStatus(OrganizationStatus.ACTIVE);
        return toResponses(activeRoutes);
    }

    private void saveVersion(ApiRoute route, String changeType) {
        RouteConfigurationVersion version = new RouteConfigurationVersion();
        version.setOrganization(route.getOrganization());
        version.setRouteId(route.getRouteId());
        version.setVersionNumber(route.getConfigurationVersion());
        version.setChangeType(changeType);
        version.setConfigurationSnapshot(objectMapper.writeValueAsString(RouteResponse.from(route)));
        version.setCreatedAt(LocalDateTime.now());
        versionRepo.save(version);
    }

    public List<RouteVersionResponse> getVersions(String routeId) {
        Organization organization = tenantContext.getOrganization();

        List<RouteVersionResponse> response = new ArrayList<>();
        List<RouteConfigurationVersion> versions = versionRepo.findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(organization.getId(), routeId);

        for (RouteConfigurationVersion version : versions) {
            response.add(RouteVersionResponse.from(version));
        }

        return response;
    }

    @Transactional(readOnly = true)
    public List<AuditRecordResponse> getAuditRecords() {
        Organization organization = tenantContext.getOrganization();

        List<AuditRecordResponse> response = new ArrayList<>();

        List<ControlPlaneAuditRecord> records = auditRecordRepository
                .findAllByOrganizationIdOrderByCreatedAtDesc(organization.getId());

        for(ControlPlaneAuditRecord record : records) {
            response.add(AuditRecordResponse.from(record));
        }
        return response;
    }
}
