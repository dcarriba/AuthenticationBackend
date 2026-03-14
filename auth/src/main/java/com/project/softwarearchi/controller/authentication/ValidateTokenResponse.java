package com.project.softwarearchi.controller.authentication;

import com.project.softwarearchi.dto.IdentityResponse;

public record ValidateTokenResponse(boolean valid, IdentityResponse identity) {}
