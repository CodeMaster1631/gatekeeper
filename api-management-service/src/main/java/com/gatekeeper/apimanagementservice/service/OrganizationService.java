package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.Mapping;
import com.gatekeeper.apimanagementservice.dto.OrganizationRequest;
import com.gatekeeper.apimanagementservice.dto.OrganizationResponse;
import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.repo.OrganizationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {
    @Autowired
    private OrganizationRepo organizationRepo;

    public OrganizationResponse createOrganization(OrganizationRequest organizationRequest) {
        Organization organization = Mapping.toOrganizationEntity(organizationRequest);
        if (organizationRepo.existsBySlug(organization.getSlug())) {
            throw new IllegalArgumentException("Organization with the same slug already exists.");
        }

        Organization savedOrganization = organizationRepo.save(organization);
        return Mapping.toOrganizationResponse(savedOrganization);
    }
}
