package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.ManagementUser;
import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;

import java.time.LocalDateTime;

public class Mapping {

    public static OrganizationResponse toOrganizationResponse(Organization organization) {
        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getSlug(),
                organization.getStatus(),
                organization.getCreatedAt(),
                organization.getUpdatedAt()
        );
    }

    public static Organization toOrganizationEntity(OrganizationRequest organizationRequest) {
        Organization organization = new Organization();
        organization.setName(organizationRequest.getName());
        organization.setSlug(organizationRequest.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        organization.setCreatedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        return organization;
    }
}