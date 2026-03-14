package com.project.softwarearchi.dto.authentication;

import com.project.softwarearchi.entity.Identity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Public identity payload")
public record IdentityResponse(
    @Schema(example = "4f98d7ed-9070-4a8a-aef2-9893873f8b8e") UUID uid,
    @Schema(example = "user1") String username,
    @Schema(example = "user1@example.com") String email,
    @Schema(example = "true") boolean verified
) {

    public static IdentityResponse from(Identity identity) {
        return new IdentityResponse(
                identity.getUid(),
                identity.getUsername(),
                identity.getEmail(),
                identity.isVerified()
        );
    }
}