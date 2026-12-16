package com.gatekeeper.apimanagementservice.controller;

import com.gatekeeper.apimanagementservice.dto.OrganizationRequest;
import com.gatekeeper.apimanagementservice.dto.OrganizationResponse;
import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {
    @Autowired
    private OrganizationService organizationService;

    // CRUD --> organization and tenant admins

    // Create organization
    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(@Valid @RequestBody OrganizationRequest organizationRequest) {
        OrganizationResponse response = organizationService.createOrganization(organizationRequest);
        return ResponseEntity.ok(response);
    }

    // Read all organization

    // Read organization by id

    // Update organization

    // Update organization status

    // Soft delete organization
}
