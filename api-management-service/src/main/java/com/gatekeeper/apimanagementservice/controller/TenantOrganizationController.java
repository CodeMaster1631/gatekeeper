package com.gatekeeper.apimanagementservice.controller;

import com.gatekeeper.apimanagementservice.dto.OrganizationResponse;
import com.gatekeeper.apimanagementservice.dto.TenantOrganizationRequest;
import com.gatekeeper.apimanagementservice.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor

@RestController
@RequestMapping("/api/tenant/organization")
public class TenantOrganizationController {

    private final OrganizationService organizationService;

    @GetMapping
    public ResponseEntity<OrganizationResponse> getOwnOrganization() {
        return ResponseEntity.ok().body(organizationService.getOwnOrganization());
    }

    @PutMapping
    public ResponseEntity<OrganizationResponse> updateOwnOrganization(@Valid @RequestBody TenantOrganizationRequest request) {
        return ResponseEntity.ok().body(organizationService.updateOwnOrganization(request));
    }

}
