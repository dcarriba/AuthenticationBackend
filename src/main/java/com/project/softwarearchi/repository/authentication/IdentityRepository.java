package com.project.softwarearchi.repository.authentication;

import com.project.softwarearchi.entity.authentication.Identity;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdentityRepository extends CrudRepository<@NonNull Identity, @NonNull UUID> {
    Optional<Identity> findByCredentials_Credential(String credential);
}
