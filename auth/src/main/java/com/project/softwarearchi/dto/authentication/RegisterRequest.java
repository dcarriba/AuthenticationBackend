package com.project.softwarearchi.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterRequest(
        @Schema(example = "user1") String username,
        @Schema(example = "user1@example.com") String email,
        @Schema(example = "P@ssword123") String password
) {
}
