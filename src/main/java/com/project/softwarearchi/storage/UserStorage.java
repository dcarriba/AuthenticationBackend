package com.project.softwarearchi.storage;

import com.project.softwarearchi.model.Credential;
import com.project.softwarearchi.model.Identity;
import com.project.softwarearchi.model.Authority;
import java.util.Optional;

public interface UserStorage {
    Optional<Identity> findIdentityByCredential(Credential credential);
    Optional<Authority> findAuthorityByCredential(Credential credential);
    void saveUser(Credential credential, Identity identity, Authority authority);
    boolean existsByCredential(Credential credential);
}
