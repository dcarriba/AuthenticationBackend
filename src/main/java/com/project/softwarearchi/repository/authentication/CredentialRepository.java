package com.project.softwarearchi.repository.authentication;

import com.project.softwarearchi.entity.authentication.Credential;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface CredentialRepository extends CrudRepository<@NonNull Credential, @NonNull Long> {
    Optional<Credential> findByCredential(String credential);
}
