package com.gatekeeper.apimanagementservice.repo;

import com.gatekeeper.apimanagementservice.entity.ApiRoute;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiRouteRepo extends JpaRepository<ApiRoute, Long> {
    boolean existsByOrganizationIdAndRouteId(Long organizationId, String routeId);

    List<ApiRoute> findAllByOrganizationId(Long organizationId);

    Optional<ApiRoute> findByIdAndOrganizationId(Long id, Long organization_id);

    List<ApiRoute> findAllByActiveTrueAndOrganizationStatus(OrganizationStatus status);
}
