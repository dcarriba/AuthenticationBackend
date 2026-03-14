package com.project.softwarearchi.dto;

import com.project.softwarearchi.entity.Identity;
import java.util.UUID;

public record IdentityResponse(UUID uid, String username, String email, boolean verified) {

    public static IdentityResponse from(Identity identity) {
        return new IdentityResponse(
                identity.getUid(),
                identity.getUsername(),
                identity.getEmail(),
                identity.isVerified()
        );
    }
}