package com.project.softwarearchi.entity.authority;

import jakarta.persistence.*;

/**
 * The {@link Authority} class represents "how" to authenticate. It contains the password and provides password hashing
 * and verification.
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "authority_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Authority {
    /** The auto-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * The constructor of the {@link Authority} class.
     */
    public Authority() {
    }

    /**
     * @return The auto-generated ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id The auto-generated ID.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Verify method.
     * 
     * @param object The object to verify.
     * @return True if the verification is successful.
     */
    public abstract boolean verify(Object object);
}
