package com.project.softwarearchi.dto.admin;

import com.project.softwarearchi.dto.authentication.IdentityResponse;
import com.project.softwarearchi.model.Group;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response returned when admin creates a user")
public record AdminRegisterResponse(
        @Schema(example = "User registered successfully") String message,
        IdentityResponse identity,
        @Schema(example = "USER") Group group,
        @Schema(example = "true") boolean verified
) {
}
