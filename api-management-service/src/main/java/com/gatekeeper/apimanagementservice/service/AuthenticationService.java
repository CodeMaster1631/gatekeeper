package com.gatekeeper.apimanagementservice.service;

import com.gatekeeper.apimanagementservice.dto.LoginRequest;
import com.gatekeeper.apimanagementservice.dto.LoginResponse;
import com.gatekeeper.apimanagementservice.entity.ManagementUser;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import com.gatekeeper.apimanagementservice.exception.ApiException;
import com.gatekeeper.apimanagementservice.repo.ManagementUserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthenticationService {
    private final ManagementUserRepo managementUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public AuthenticationService(
            ManagementUserRepo managementUserRepo,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${gatekeeper.jwt.expiration-seconds}") long expirationSeconds
    ) {
        this.managementUserRepo = managementUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }

    @Transactional
    public LoginResponse login(LoginRequest loginRequest) {
        ManagementUser user = managementUserRepo.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "User not found"));

        if (!user.isEnabled() || !passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid username or password");
        }

        if (user.getOrganization() != null && user.getOrganization().getStatus() != OrganizationStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Organization is not active");
        }

        Instant issuedAt = Instant.now();
        String role = user.getRole().getName();
        Long organizationId = user.getOrganization() != null ? user.getOrganization().getId() : null;

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("gatekeeper-api-management-service")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(expirationSeconds))
                .subject(user.getUsername())
                .claim("role", role);

        if (organizationId != null) {
            claims.claim("organizationId", organizationId);
        }

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();

        return new LoginResponse(token, "Bearer", expirationSeconds, role, organizationId);
    }
}
