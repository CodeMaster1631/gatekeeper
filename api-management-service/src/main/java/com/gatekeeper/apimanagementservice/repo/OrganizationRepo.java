package com.gatekeeper.apimanagementservice.repo;

import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepo extends JpaRepository<Organization, Long> {
    boolean existsBySlug(String slug);
    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus organizationStatus);

    // Find all organizations that are not deleted
    @Query("SELECT o FROM Organization o WHERE o.status != 'DELETED'")
    List<Organization> findOrganizations();
}
