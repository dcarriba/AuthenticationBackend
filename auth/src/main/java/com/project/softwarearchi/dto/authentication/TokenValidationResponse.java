package com.project.softwarearchi.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token validation response")
public record TokenValidationResponse(
        @Schema(example = "true") boolean valid,
        IdentityResponse identity
) {
}
