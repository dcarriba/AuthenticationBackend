package com.project.softwarearchi.model;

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

    @OneToMany(mappedBy = "uid", cascade = CascadeType.ALL, orphanRemoval = true)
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

    @Override
    public String toString() {
        return "Identity{" +
                "id='" + id + '\'' +
                ", uid=" + uid +
                '}';
    }
}
