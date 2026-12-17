package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.*;
import com.gatekeeper.apimanagementservice.entity.ManagementUser;
import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import com.gatekeeper.apimanagementservice.entity.Role;
import com.gatekeeper.apimanagementservice.exception.ApiException;
import com.gatekeeper.apimanagementservice.exception.OrganizationNotFoundException;
import com.gatekeeper.apimanagementservice.repo.ManagementUserRepo;
import com.gatekeeper.apimanagementservice.repo.OrganizationRepo;
import com.gatekeeper.apimanagementservice.repo.RoleRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganizationService {
    @Autowired
    private OrganizationRepo organizationRepo;

    @Autowired
    private ManagementUserRepo managementUserRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private TenantContext tenantContext;

    @Transactional
    public OrganizationResponse createOrganization(OrganizationRequest organizationRequest) {
        Organization organization = Mapping.toOrganizationEntity(organizationRequest);
        if (organizationRepo.existsBySlug(organization.getSlug())) {
            throw new OrganizationNotFoundException("Organization with the same slug already exists.");
        }

        Organization savedOrganization = organizationRepo.save(organization);
        return Mapping.toOrganizationResponse(savedOrganization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAllOrganizations() {
        List<Organization> organizations = organizationRepo.findOrganizations();
        return organizations.stream()
                .map(Mapping::toOrganizationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(Long id) {
        Organization organization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + id));

        return Mapping.toOrganizationResponse(organization);
    }

    @Transactional
    public OrganizationResponse updateOrganization(Long id, OrganizationRequest organizationRequest) {
        Organization existingOrganization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + id));

        if (organizationRepo.existsBySlug(organizationRequest.getSlug())) {
            throw new RuntimeException("Slug already exists: " + organizationRequest.getSlug());
        }

        existingOrganization.setName(organizationRequest.getName());
        existingOrganization.setSlug(organizationRequest.getSlug());
        existingOrganization.setUpdatedAt(LocalDateTime.now());

        Organization updatedOrganization = organizationRepo.save(existingOrganization);
        return Mapping.toOrganizationResponse(updatedOrganization);
    }

    @Transactional
    public OrganizationResponse updateOrganizationStatus(Long id, OrganizationStatusRequest statusRequest) {
        Organization existingOrganization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + id));

        if (statusRequest.getStatus() == OrganizationStatus.DELETED) {
            throw new IllegalArgumentException("Use soft delete method instead.");
        }

        existingOrganization.setStatus(statusRequest.getStatus());
        existingOrganization.setUpdatedAt(LocalDateTime.now());

        Organization updatedOrganization = organizationRepo.save(existingOrganization);
        return Mapping.toOrganizationResponse(updatedOrganization);
    }

    @Transactional
    public void deleteOrganization(Long id) {
        Organization existingOrganization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + id));

        existingOrganization.setStatus(OrganizationStatus.DELETED);
        existingOrganization.setDeletedAt(LocalDateTime.now());
        existingOrganization.setUpdatedAt(LocalDateTime.now());

        organizationRepo.save(existingOrganization);
    }

    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest tenantAdminRequest) {
        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + organizationId));

        if (managementUserRepo.existsByOrganizationId(organizationId)) {
            throw new IllegalArgumentException("Tenant admin already exists for this organization.");
        }

        if (managementUserRepo.findByUsername(tenantAdminRequest.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        LocalDateTime now = LocalDateTime.now();

        Role role = roleRepo.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new IllegalArgumentException("Role 'TENANT_ADMIN' not found."));

        ManagementUser managementUser = new ManagementUser();
        managementUser.setRole(role);
        managementUser.setUsername(tenantAdminRequest.getUsername());
        managementUser.setPasswordHash(passwordEncoder.encode(tenantAdminRequest.getPassword()));
        managementUser.setOrganization(organization);
        managementUser.setEnabled(true);
        managementUser.setCreatedAt(now);
        managementUser.setUpdatedAt(now);

        managementUserRepo.save(managementUser);
        return new TenantAdminResponse(tenantAdminRequest.getUsername(), tenantAdminRequest.getPassword(), organization.getName());

    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + organizationId));

        ManagementUser managementUser = managementUserRepo.findByOrganizationId(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant admin not found for this organization."));

        return new TenantAdminResponse(managementUser.getUsername(), null, organization.getName());
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest tenantAdminRequest) {
        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + organizationId));

        ManagementUser managementUser = managementUserRepo.findByOrganizationId(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant admin not found for this organization."));

        if (!managementUser.getUsername().equals(tenantAdminRequest.getUsername()) &&
                managementUserRepo.findByUsername(tenantAdminRequest.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }

        managementUser.setUsername(tenantAdminRequest.getUsername());
        managementUser.setPasswordHash(passwordEncoder.encode(tenantAdminRequest.getPassword()));
        managementUser.setUpdatedAt(LocalDateTime.now());

        ManagementUser updatedManagementUser = managementUserRepo.save(managementUser);
        return new TenantAdminResponse(updatedManagementUser.getUsername(), tenantAdminRequest.getPassword(), organization.getName());
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + organizationId));

        ManagementUser managementUser = managementUserRepo.findByOrganizationId(organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant admin not found for this organization."));

        managementUserRepo.delete(managementUser);
    }

    // Tenant admin operations

    @Transactional(readOnly = true)
    public OrganizationResponse getOwnOrganization() {
        Organization organization = tenantContext.getOrganization();
        return Mapping.toOrganizationResponse(organization);
    }

    @Transactional
    public OrganizationResponse updateOwnOrganization(TenantOrganizationRequest tenantOrganizationRequest) {
        Organization organization = tenantContext.getOrganization();

        String currentName = organization.getName();
        String newName = tenantOrganizationRequest.getName();

        if (currentName.equals(newName)) {
            throw new ApiException(HttpStatus.CONFLICT, "The organization already has same name.");
        }

        organization.setName(newName);
        organization.setUpdatedAt(LocalDateTime.now());
        organizationRepo.save(organization);

        return Mapping.toOrganizationResponse(organization);
    }
}
