package com.gatekeeper.apimanagementservice.repo;

import com.gatekeeper.apimanagementservice.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizationRepo extends JpaRepository<Organization, Long> {
    boolean existsBySlug(String slug);
}
