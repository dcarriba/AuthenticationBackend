package com.project.softwarearchi.dto.authentication;

import io.swagger.v3.oas.annotations.media.Schema;

public record LogoutRequest(
        @Schema(example = "eyJhbGciOi...") String token
) {
}
