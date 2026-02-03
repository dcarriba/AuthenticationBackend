package com.project.softwarearchi.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.UUID;

/**
 * The {@link Identity} class represents "who" the user is. It contains an id and uid for user identification.
 */
@Entity
public class Identity {
    /** The id. */
    private String id;

    /** The automatically generated unique identifier. */
    @Id
    private UUID uid;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "authority_id", referencedColumnName = "id")
    @JsonIgnore
    private Authority authority;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "credential", referencedColumnName = "credential")
    @JsonIgnore
    private Credential credential;

    @OneToMany(mappedBy = "identity", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Collection<Token> tokens;

    /**
     * The constructor of the {@link Identity} class.
     */
    protected Identity() {
        this.uid = UUID.randomUUID();
    }

    /**
     * The constructor of the {@link Identity} class.
     *
     * @param id The id.
     */
    public Identity(String id) {
        this.id = id;
        this.uid = UUID.randomUUID();
    }

    /**
     * The constructor of the {@link Identity} class.
     *
     * @param id The id.
     */
    public Identity(String id, UUID uid) {
        this.id = id;
        this.uid = uid;
    }

    /**
     * @return The id.
     */
    public String getId() {
        return id;
    }

    /**
     * @param id The id.
     */
    public void setId(String id) {
        this.id = id;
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
     * @return The credential.
     */
    public Credential getCredential() {
        return credential;
    }

    /**
     * @param credential The credential.
     */
    public void setCredential(Credential credential) {
        this.credential = credential;
    }

    @Override
    public String toString() {
        return "Identity{" +
                "id='" + id + '\'' +
                ", uid=" + uid +
                '}';
    }
}
