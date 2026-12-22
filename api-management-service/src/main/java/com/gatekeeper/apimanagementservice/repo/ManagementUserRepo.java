package com.gatekeeper.apimanagementservice.repo;

import com.gatekeeper.apimanagementservice.entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ManagementUserRepo extends JpaRepository<ManagementUser, Long> {

    boolean existsByOrganizationId(Long username);

    Optional<ManagementUser> findByUsername(String username);

    Optional<ManagementUser> findByOrganizationId(Long organizationId);

}
