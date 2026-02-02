package com.project.softwarearchi.repository;

import com.project.softwarearchi.model.Identity;
import org.springframework.data.repository.CrudRepository;

import java.util.UUID;

public interface IdentityRepository extends CrudRepository<Identity, UUID> {
}