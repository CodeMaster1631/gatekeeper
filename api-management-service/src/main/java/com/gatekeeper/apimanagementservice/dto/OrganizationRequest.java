package com.gatekeeper.apimanagementservice.dto;

import com.gatekeeper.apimanagementservice.entity.Organization;
import com.gatekeeper.apimanagementservice.entity.OrganizationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
public class OrganizationRequest {

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 50)
    @Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Slug must contain only lowercase letters, numbers, and hyphens.")
    private String slug;

    public static Organization toEntity(OrganizationRequest organizationRequest) {
        Organization organization = new Organization();
        organization.setName(organizationRequest.getName());
        organization.setSlug(organizationRequest.getSlug());
        organization.setStatus(OrganizationStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();

        organization.setCreatedAt(now);
        organization.setUpdatedAt(now);

        return organization;
    }
}
