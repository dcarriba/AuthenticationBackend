package com.project.softwarearchi.repository;

import com.project.softwarearchi.entity.credential.Credential;
import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import org.jspecify.annotations.NonNull;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface CredentialRepository extends CrudRepository<@NonNull Credential, @NonNull Long> {
    List<Credential> findByIdentity(Identity identity);
    List<Credential> findByIdentity_Uid(UUID uid);
    List<Credential> findByGroup(Group group);
}
