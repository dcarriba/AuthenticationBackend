package com.project.softwarearchi.controller.admin;

import com.project.softwarearchi.model.Group;

public record AdminRegisterRequest(String username, String email, String password, Group group) {}