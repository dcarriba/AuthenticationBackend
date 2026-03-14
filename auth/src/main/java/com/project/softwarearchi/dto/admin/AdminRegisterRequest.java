package com.project.softwarearchi.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;

public record AdminRegisterRequest(
        @Schema(example = "user2") String username,
        @Schema(example = "user2@example.com") String email,
        @Schema(example = "P@ssword123") String password,
        @Schema(example = "USER") String group
) {
}
