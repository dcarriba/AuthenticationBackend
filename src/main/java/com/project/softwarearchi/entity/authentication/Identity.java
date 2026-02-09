package com.project.softwarearchi.entity.authentication;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

/**
 * The {@link Identity} class represents "who" the user is. It contains a unique identifier for user identification.
 */
@Entity
public class Identity {
    /** The automatically generated unique identifier. */
    @Id
    private UUID uid;
    private String username;

    /** The identity's associated authority (i.e. password). */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "authority_id", referencedColumnName = "id")
    @JsonIgnore
    private Authority authority;

    /** The credentials where this identity is associated to. */
    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private final Collection<Credential> credentials = new ArrayList<>();

    /** The tokens where this identity is associated to. */
    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private final Collection<Token> tokens = new ArrayList<>();

    /**
     * The constructor of the {@link Identity} class.
     */
    public Identity() {
        this.uid = UUID.randomUUID();
    }

    /**
     * The constructor of the {@link Identity} class.
     *
     * @param uid The unique identifier.
     */
    public Identity(UUID uid) {
        this.uid = uid;
    }
    public Identity (String username){
        this.uid = UUID.randomUUID();
        this.username = username;
    }

    public Identity(String username, UUID uid) {
        this.username = username;
        this.uid = uid;
    }

    /**
     * @return The automatically generated unique identifier.
     */
    public UUID getUid() {
        return uid;
    }

    /**
     * @param uid The automatically generated unique identifier.
     */
    public void setUid(UUID uid) {
        this.uid = uid;
    }

    /**
     * @return The authority.
     */
    public Authority getAuthority() {
        return authority;
    }

    /**
     * @param authority The authority.
     */
    public void setAuthority(Authority authority) {
        this.authority = authority;
    }

    /**
     * @return An unmodifiable view of the credentials.
     */
    public Collection<Credential> getCredentials() {
        return Collections.unmodifiableCollection(credentials);
    }

    /**
     * Associates the identity to the given credential.
     *
     * @param credential The credential.
     */
    public void addCredential(Credential credential) {
        credentials.add(credential);
        credential.setIdentity(this);
    }

    /**
     * Removes the association of the identity to the given credential.
     *
     * @param credential The credential to remove.
     */
    public void removeCredential(Credential credential) {
        credentials.remove(credential);
        credential.setIdentity(null);
    }

    /**
     * @return An unmodifiable view of the tokens.
     */
    public Collection<Token> getTokens() {
        return Collections.unmodifiableCollection(tokens);
    }

    /**
     * Associates the identity to the given token.
     *
     * @param token The token.
     */
    public void addToken(Token token) {
        tokens.add(token);
        token.setIdentity(this);
    }

    /**
     * Removes the association of the identity to the given token.
     *
     * @param token The token.
     */
    public void removeToken(Token token) {
        tokens.remove(token);
        token.setIdentity(null);
    }

    /**
     * @return username
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String toString() {
        return "Identity{" +
                "uid=" + uid +
                '}';
    }
}
