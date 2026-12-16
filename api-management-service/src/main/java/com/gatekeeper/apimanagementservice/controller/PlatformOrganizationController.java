package com.gatekeeper.apimanagementservice.controller;

import com.gatekeeper.apimanagementservice.dto.*;
import com.gatekeeper.apimanagementservice.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.parser.Entity;
import java.util.List;

@RestController
@RequestMapping("/api/platform/organizations")
public class PlatformOrganizationController {
    @Autowired
    private OrganizationService organizationService;

    // Endpoints for CRUD operations on organizations

    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(@Valid @RequestBody OrganizationRequest organizationRequest) {
        OrganizationResponse response = organizationService.createOrganization(organizationRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping()
    public ResponseEntity<List<OrganizationResponse>> getAllOrganizations() {
        List<OrganizationResponse> organizations = organizationService.getAllOrganizations();
        return ResponseEntity.ok(organizations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getOrganizationById(@PathVariable Long id) {
        OrganizationResponse organization = organizationService.getOrganizationById(id);
        return ResponseEntity.ok(organization);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> updateOrganization(@PathVariable Long id, @Valid @RequestBody OrganizationRequest organizationRequest) {
        return ResponseEntity.ok(organizationService.updateOrganization(id, organizationRequest));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> updateOrganizationStatus(@PathVariable Long id, @Valid @RequestBody OrganizationStatusRequest statusRequest) {
        return ResponseEntity.ok(organizationService.updateOrganizationStatus(id, statusRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrganization(@PathVariable Long id) {
        organizationService.deleteOrganization(id);
        return ResponseEntity.noContent().build();
    }

    // Endpoints for CRUD operations on tenant admins

    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(@PathVariable Long organizationId, @Valid @RequestBody TenantAdminRequest tenantAdminRequest) {
        TenantAdminResponse tenantAdminResponse = organizationService.createTenantAdmin(organizationId, tenantAdminRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(tenantAdminResponse);
    }

    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(@PathVariable Long organizationId) {
        TenantAdminResponse tenantAdminResponse = organizationService.getTenantAdmin(organizationId);
        return ResponseEntity.ok(tenantAdminResponse);
    }

    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable Long organizationId, @Valid @RequestBody TenantAdminRequest tenantAdminRequest) {
        TenantAdminResponse tenantAdminResponse = organizationService.updateTenantAdmin(organizationId, tenantAdminRequest);
        return ResponseEntity.ok(tenantAdminResponse);
    }

    @DeleteMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<Void> deleteTenantAdmin(@PathVariable Long organizationId) {
        organizationService.deleteTenantAdmin(organizationId);
        return ResponseEntity.noContent().build();
    }

}
