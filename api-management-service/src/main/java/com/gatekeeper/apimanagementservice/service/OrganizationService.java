package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.*;
import com.gatekeeper.apimanagementservice.entity.ManagementUser;
import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import com.gatekeeper.apimanagementservice.entity.Role;
import com.gatekeeper.apimanagementservice.event.GatewayConfigurationEventService;
import com.gatekeeper.apimanagementservice.exception.ApiException;
import com.gatekeeper.apimanagementservice.repo.ManagementUserRepo;
import com.gatekeeper.apimanagementservice.repo.OrganizationRepo;
import com.gatekeeper.apimanagementservice.repo.RoleRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor

@Service
public class OrganizationService {

    private final OrganizationRepo organizationRepo;
    private final ManagementUserRepo managementUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepo roleRepo;
    private final TenantContext tenantContext;
    private final AuditService auditService;
    private final GatewayConfigurationEventService gatewayConfigurationEventService;


    // Organization CRUD operations


    @Transactional
    public OrganizationResponse createOrganization(OrganizationRequest organizationRequest) {
        long startedAt = System.nanoTime();

        if (organizationRepo.existsBySlug(organizationRequest.getSlug())) {
            throw new ApiException(HttpStatus.CONFLICT, "Slug already exists: " + organizationRequest.getSlug());
        }

        Organization organization = OrganizationRequest.toEntity(organizationRequest);

        Organization savedOrganization = organizationRepo.save(organization);

        auditService.record(savedOrganization, "CREATE_ORGANIZATION", "ORGANIZATION",
                savedOrganization.getId().toString(), startedAt,
                "Organization created");

        return OrganizationResponse.from(savedOrganization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAllOrganizations() {
        List<Organization> organizations = organizationRepo.findAllByStatusNotDeleted();

        return organizations.stream()
                .map(OrganizationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(Long id) {
        Organization organization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + id));

        return OrganizationResponse.from(organization);
    }

    @Transactional
    public OrganizationResponse updateOrganization(Long id, OrganizationRequest organizationRequest) {
        long startedAt = System.nanoTime();

        Organization existingOrganization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + id));

        if (organizationRepo.existsBySlugAndIdNot(organizationRequest.getSlug(), id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Slug already exists: " + organizationRequest.getSlug());
        }

        existingOrganization.setName(organizationRequest.getName());
        existingOrganization.setSlug(organizationRequest.getSlug());
        existingOrganization.setUpdatedAt(LocalDateTime.now());

        auditService.record(existingOrganization, "UPDATE_ORGANIZATION",
                "ORGANIZATION", id.toString(), startedAt,
                "Organization name and slug updated");

        Organization updatedOrganization = organizationRepo.save(existingOrganization);
        gatewayConfigurationEventService.publish("UPDATED", updatedOrganization.getId(), null, null);
        return OrganizationResponse.from(updatedOrganization);
    }

    @Transactional
    public OrganizationResponse updateOrganizationStatus(Long id, OrganizationStatusRequest statusRequest) {
        long startedAt = System.nanoTime();

        Organization existingOrganization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + id));

        if (statusRequest.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot set status to DELETED using this endpoint. Use DELETE endpoint instead.");
        }

        existingOrganization.setStatus(statusRequest.getStatus());
        existingOrganization.setUpdatedAt(LocalDateTime.now());

        auditService.record(existingOrganization, "UPDATE_ORGANIZATION",
                "ORGANIZATION", id.toString(), startedAt,
                "Organization status updated");

        Organization updatedOrganization = organizationRepo.save(existingOrganization);
        gatewayConfigurationEventService.publish("UPDATED", updatedOrganization.getId(), null, null);
        return OrganizationResponse.from(updatedOrganization);
    }

    @Transactional
    public void deleteOrganization(Long id) {
        long startedAt = System.nanoTime();

        Organization existingOrganization = organizationRepo.findByIdAndStatusNot(id, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + id));

        LocalDateTime now = LocalDateTime.now();

        existingOrganization.setStatus(OrganizationStatus.DELETED);
        existingOrganization.setDeletedAt(now);
        existingOrganization.setUpdatedAt(now);

        auditService.record(existingOrganization, "DELETE_ORGANIZATION",
                "ORGANIZATION", id.toString(), startedAt,
                "Organization deleted");

        organizationRepo.save(existingOrganization);
        gatewayConfigurationEventService.publish("DELETED", existingOrganization.getId(), null, null);
    }


    // Tenant admin CRUD operations


    @Transactional
    public TenantAdminResponse createTenantAdmin(Long organizationId, TenantAdminRequest tenantAdminRequest) {
        long startedAt = System.nanoTime();

        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + organizationId));

        if (managementUserRepo.existsByOrganizationId(organizationId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Tenant admin already exists for this organization.");
        }

        if (managementUserRepo.findByUsername(tenantAdminRequest.getUsername()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists.");
        }

        LocalDateTime now = LocalDateTime.now();

        Role role = roleRepo.findByName("TENANT_ADMIN")
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Role 'TENANT_ADMIN' not found."));

        ManagementUser user = new ManagementUser();
        user.setRole(role);
        user.setUsername(tenantAdminRequest.getUsername());
        user.setPasswordHash(passwordEncoder.encode(tenantAdminRequest.getPassword()));
        user.setOrganization(organization);
        user.setEnabled(true);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        ManagementUser savedUser = managementUserRepo.save(user);

        auditService.record(organization, "CREATE_TENANT_ADMIN",
                "MANAGEMENT_USER", savedUser.getId().toString(),
                startedAt, "Tenant administrator created for organization: " + organization.getName());

        return new TenantAdminResponse(
                tenantAdminRequest.getUsername(),
                tenantAdminRequest.getPassword(),
                organization.getName()
        );

    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long organizationId) {
        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + organizationId));

        ManagementUser managementUser = managementUserRepo.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant admin not found for this organization."));

        return new TenantAdminResponse(
                managementUser.getUsername(),
                null,
                organization.getName());
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long organizationId, TenantAdminRequest tenantAdminRequest) {
        long startedAt = System.nanoTime();

        Organization organization = organizationRepo.findByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + organizationId));

        ManagementUser managementUser = managementUserRepo.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant admin not found for this organization."));

        if (!managementUser.getUsername().equals(tenantAdminRequest.getUsername()) &&
                managementUserRepo.findByUsername(tenantAdminRequest.getUsername()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists.");
        }

        managementUser.setUsername(tenantAdminRequest.getUsername());
        managementUser.setPasswordHash(passwordEncoder.encode(tenantAdminRequest.getPassword()));
        managementUser.setUpdatedAt(LocalDateTime.now());

        auditService.record(managementUser.getOrganization(), "UPDATE_TENANT_ADMIN",
                "MANAGEMENT_USER", managementUser.getId().toString(), startedAt,
                "Tenant administrator updated");

        ManagementUser updatedManagementUser = managementUserRepo.save(managementUser);
        return new TenantAdminResponse(
                updatedManagementUser.getUsername(),
                tenantAdminRequest.getPassword(),
                organization.getName()
        );
    }

    @Transactional
    public void deleteTenantAdmin(Long organizationId) {
        long startedAt = System.nanoTime();

        if (!organizationRepo.existsByIdAndStatusNot(organizationId, OrganizationStatus.DELETED)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Organization not found with id: " + organizationId);
        }

        ManagementUser managementUser = managementUserRepo.findByOrganizationId(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Tenant admin not found for this organization."));

        auditService.record(managementUser.getOrganization(), "DELETE_TENANT_ADMIN",
                "MANAGEMENT_USER", managementUser.getId().toString(), startedAt,
                "Tenant administrator deleted");

        managementUserRepo.delete(managementUser);
    }


    // Tenant admin operations


    @Transactional(readOnly = true)
    public OrganizationResponse getOwnOrganization() {
        Organization organization = tenantContext.getOrganization();
        return OrganizationResponse.from(organization);
    }

    @Transactional
    public OrganizationResponse updateOwnOrganization(TenantOrganizationRequest tenantOrganizationRequest) {
        long startedAt = System.nanoTime();

        Organization organization = tenantContext.getOrganization();

        String currentName = organization.getName();
        String newName = tenantOrganizationRequest.getName();

        if (currentName.equals(newName)) {
            throw new ApiException(HttpStatus.CONFLICT, "The organization already has same name.");
        }

        organization.setName(newName);
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.record(organization, "UPDATE_OWN_ORGANIZATION",
                "ORGANIZATION", organization.getId().toString(), startedAt,
                "Tenant updated its organization name");

        organizationRepo.save(organization);

        return OrganizationResponse.from(organization);
    }
}
