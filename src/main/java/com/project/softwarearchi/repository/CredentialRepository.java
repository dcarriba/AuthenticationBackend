package com.project.softwarearchi.repository;

import com.project.softwarearchi.entity.Credential;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CredentialRepository extends CrudRepository<@NonNull Credential, @NonNull String> {
    Optional<Credential> findByCredential(String credential);
}
