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

    boolean existsBySlugAndIdNot(String slug, Long id);

    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus organizationStatus);

    @Query("SELECT o FROM Organization o WHERE o.status <> 'DELETED'")
    List<Organization> findAllByStatusNotDeleted();

    boolean existsByIdAndStatusNot(Long organizationId, OrganizationStatus status);

}
