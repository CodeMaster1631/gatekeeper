package com.gatekeeper.apimanagementservice.repo;

import com.gatekeeper.apimanagementservice.entity.RouteConfigurationVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteConfigVersionRepo extends JpaRepository<RouteConfigurationVersion, Long> {
    List<RouteConfigurationVersion> findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(Long organizationId, String routeId);
}
