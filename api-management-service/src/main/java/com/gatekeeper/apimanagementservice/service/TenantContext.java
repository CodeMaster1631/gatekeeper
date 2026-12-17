package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import com.gatekeeper.apimanagementservice.exception.IdentityNotFoundException;
import com.gatekeeper.apimanagementservice.exception.OrganizationNotFoundException;
import com.gatekeeper.apimanagementservice.repo.OrganizationRepo;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {
    private final OrganizationRepo organizationRepository;

    public TenantContext(OrganizationRepo organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    public Organization getOrganization() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken)) {
            throw new IdentityNotFoundException(HttpStatus.FORBIDDEN, "Tenant identity is missing.");
        }

        Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("organizationId");

        if (organizationId == null) {
            throw new IdentityNotFoundException(HttpStatus.FORBIDDEN, "Tenant identity is missing.");
        }

        Organization organization = organizationRepository.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + organizationId));

        if (organization.getStatus() != OrganizationStatus.ACTIVE) {
            throw new IdentityNotFoundException(HttpStatus.FORBIDDEN, "The organization is not active.");

        }
        return organization;
    }
}
