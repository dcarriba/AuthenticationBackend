package com.project.softwarearchi.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "user1") String username,
        @Schema(example = "P@ssword123") String password
) {
}
