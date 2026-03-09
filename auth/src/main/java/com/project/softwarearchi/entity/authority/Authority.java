package com.project.softwarearchi.entity.authority;

import com.project.softwarearchi.entity.Identity;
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

    /** The authority's associated identity. */
    @ManyToOne
    @JoinColumn(name = "identity_uid", referencedColumnName = "uid")
    private Identity identity;

    /**
     * The default constructor of the {@link Authority} class.
     */
    public Authority() {
    }

    /**
     * The constructor of the {@link Authority} class.
     *
     * @param identity The identity to associate with this authority.
     */
    public Authority(Identity identity) {
        identity.addAuthority(this);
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

    public Identity getIdentity() {
        return identity;
    }

    public void setIdentity(Identity identity) {
        this.identity = identity;
    }

    /**
     * Verify method.
     * 
     * @param object The object to verify.
     * @return True if the verification is successful.
     */
    public abstract boolean verify(Object object);
}
