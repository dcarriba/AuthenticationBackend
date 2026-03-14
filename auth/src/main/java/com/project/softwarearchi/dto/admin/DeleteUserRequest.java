package com.project.softwarearchi.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;

public record DeleteUserRequest(
        @Schema(example = "user2") String username
) {
}
