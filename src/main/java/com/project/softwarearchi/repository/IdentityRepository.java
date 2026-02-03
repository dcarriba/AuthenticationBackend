package com.project.softwarearchi.repository;

import com.project.softwarearchi.entity.Identity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdentityRepository extends CrudRepository<@NonNull Identity, @NonNull UUID> {
    Optional<Identity> findById(String id);
    Optional<Identity> findByCredential_Credential(String credential);
}