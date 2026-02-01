package com.project.softwarearchi.service;

import com.project.softwarearchi.model.Authority;
import com.project.softwarearchi.model.Credential;
import com.project.softwarearchi.model.Identity;
import com.project.softwarearchi.model.Token;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * The {@link AuthenticationService} class is a service to handle authentication operations.
 */
@Service
public class AuthenticationService {
    
    // In-memory storage (can be replaced with a database)
    private final Map<Credential, Identity> identities = new HashMap<>();
    private final Map<Credential, Authority> authorities = new HashMap<>();
    private final Map<String, Token> tokens = new HashMap<>();
    private final Map<UUID, Credential> uidToCredentialMap = new HashMap<>();

    /**
     * Registers a new user with credential and password.
     *
     * @param credential Credential given by the user.
     * @param password Password given by the user.
     */
    public Identity register(Credential credential, String password) {
        if (identities.containsKey(credential)) {
            throw new IllegalArgumentException("User already exists");
        }

        Identity identity = new Identity(credential.getCredential());
        Authority authority = new Authority(password);

        identities.put(credential, identity);
        authorities.put(credential, authority);
        uidToCredentialMap.put(identity.getUid(), credential);

        return identity;
    }

    /**
     * Authenticates user and generates token.
     *
     * @param credential The credential given by the user.
     * @param password The password given by the user.
     * @return The generated token.
     */
    public Optional<Token> authenticate(Credential credential, String password) {
        Identity identity = identities.get(credential);
        Authority authority = authorities.get(credential);

        if (identity == null || authority == null) {
            return Optional.empty();
        }

        if (!authority.verifyPassword(password)) {
            return Optional.empty();
        }

        Token token = new Token(identity.getUid());
        tokens.put(token.getTokenValue(), token);

        return Optional.of(token);
    }

    /**
     * Validates a token.
     *
     * @return If the token is valid.
     */
    public boolean validateToken(String tokenValue) {
        Token token = tokens.get(tokenValue);
        return token != null && token.isValid();
    }

    /**
     * Gets the identity from a token
     *
     * @param tokenValue The token value.
     */
    public Optional<Identity> getIdentityFromToken(String tokenValue) {
        Token token = tokens.get(tokenValue);
        if (token == null || !token.isValid()) {
            return Optional.empty();
        }

        Credential credential = uidToCredentialMap.get(token.getUid());
        return Optional.ofNullable(identities.get(credential));
    }

    /**
     * Logouts the user (i.e. invalidates the token)
     *
     * @param tokenValue The token value.
     */
    public void logout(String tokenValue) {
        tokens.remove(tokenValue);
    }

    /**
     * Gets the identity using a credential.
     *
     * @param credential The credential given by the user.
     */
    public Optional<Identity> getIdentity(Credential credential) {
        return Optional.ofNullable(identities.get(credential));
    }
}
