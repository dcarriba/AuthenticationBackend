package com.project.softwarearchi.storage;

import com.project.softwarearchi.model.Credential;
import com.project.softwarearchi.model.Identity;
import com.project.softwarearchi.model.Authority;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;


@Component
public class InMemoryUserStorage implements UserStorage {
    private final Map<Credential, Identity> identities = new HashMap<>();
    private final Map<Credential, Authority> authorities = new HashMap<>();

    @Override
    public Optional<Identity> findIdentityByCredential(Credential credential) {
        return Optional.ofNullable(identities.get(credential));
    }

    @Override
    public Optional<Authority> findAuthorityByCredential(Credential credential) {
        return Optional.ofNullable(authorities.get(credential));
    }

    @Override
    public void saveUser(Credential credential, Identity identity, Authority authority) {
        identities.put(credential, identity);
        authorities.put(credential, authority);
    }

    @Override
    public boolean existsByCredential(Credential credential) {
        return identities.containsKey(credential);
    }
}
