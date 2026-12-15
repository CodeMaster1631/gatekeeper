package com.gatekeeper.apimanagementservice.repo;

import com.gatekeeper.apimanagementservice.entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ManagementUserRepo extends JpaRepository<ManagementUser, Long> {
    Optional<ManagementUser> findByUsername(String username);
}
