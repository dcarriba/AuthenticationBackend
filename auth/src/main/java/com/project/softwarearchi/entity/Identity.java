package com.project.softwarearchi.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.project.softwarearchi.entity.credential.Credential;
import com.project.softwarearchi.entity.authority.Authority;
import com.project.softwarearchi.model.Group;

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

    @Column(unique = true, nullable = false)
    private  String email;

    private boolean verified = false;


    /** The username of the identity. */
    @Column(unique = true, nullable = false)
    private String username;

    // TODO: have multiple authorities and authority types
    /** The authorities where this identity is associated to. */
    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private final Collection<Authority> authorities = new ArrayList<>();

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

    /**
     * The constructor of the {@link Identity} class.
     *
     * @param username The username of the identity.
     */
    public Identity (String username){
        this.uid = UUID.randomUUID();
        this.username = username;
    }

    /**
     * The constructor of the {@link Identity} class.
     *
     * @param username The username of the identity.
     * @param uid The unique identifier.
     */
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
     * @return The username of the identity.
     */
    public String getUsername() {
        return username;
    }

    /**
     * @param username The username of the identity.
     */
    public void setUsername(String username) {
        this.username = username;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
    /**
     * @return An unmodifiable view of the authorities.
     */
    public Collection<Authority> getAuthorities() {
        return Collections.unmodifiableCollection(authorities);
    }

    /**
     * Associates the identity to the given authority.
     *
     * @param authority The authority.
     */
    public void addAuthority(Authority authority) {
        authorities.add(authority);
        authority.setIdentity(this);
    }

    /**
     * Removes the association of the identity to the given authority.
     *
     * @param authority The authority.
     */
    public void removeAuthority(Authority authority) {
        authorities.remove(authority);
        authority.setIdentity(null);
    }

    /**
     * @return An unmodifiable view of the credentials.
     */
    public Collection<Credential> getCredentials() {
        return Collections.unmodifiableCollection(credentials);
    }

    @JsonIgnore
    public Group getCredentialGroup() {
        return credentials.stream()
                .findFirst()
                .map(Credential::getGroup)
                .orElse(null);
    }

    public boolean hasAdminCredential() {
        return credentials.stream().anyMatch(c -> Group.ADMIN.equals(c.getGroup()));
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

    @Override
    public String toString() {
        return "Identity{" +
                "uid=" + uid +
                ", username='" + username + '\'' +
                '}';
    }
}
