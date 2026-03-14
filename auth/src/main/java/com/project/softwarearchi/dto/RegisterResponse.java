package com.project.softwarearchi.dto;

import com.project.softwarearchi.model.Group;

public record RegisterResponse(String message, IdentityResponse identity, Group group, boolean verified) {}
