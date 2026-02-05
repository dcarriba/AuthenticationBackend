package com.project.softwarearchi.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.UUID;

/**
 * The {@link Identity} class represents "who" the user is. It contains a unique identifier for user identification.
 */
@Entity
public class Identity {
    /** The automatically generated unique identifier. */
    @Id
    private UUID uid;

    /** The identity's associated authority (i.e. password). */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "authority_id", referencedColumnName = "id")
    @JsonIgnore
    private Authority authority;

    /** The identity's associated credentials. */
    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Collection<Credential> credentials;

    /** The identity's associated tokens. */
    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Collection<Token> tokens;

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
     * @return The credentials.
     */
    public Collection<Credential> getCredentials() {
        return credentials;
    }

    /**
     * @param credentials The credentials.
     */
    public void setCredentials(Collection<Credential> credentials) {
        this.credentials = credentials;
    }

    public Collection<Token> getTokens() {
        return tokens;
    }

    public void setTokens(Collection<Token> tokens) {
        this.tokens = tokens;
    }

    @Override
    public String toString() {
        return "Identity{" +
                "uid=" + uid +
                '}';
    }
}
