package com.project.softwarearchi.entity.credential;

import com.project.softwarearchi.entity.Identity;
import com.project.softwarearchi.model.Group;
import jakarta.persistence.*;

/**
 * The {@link Credential} class represents "what" the user has, role/access definitions
 * <p>
 * TODO: maybe add more fields than just group to define role/access definitions (?)
 *  or maybe add classes implementing Group (?)
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "credential_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Credential {
    /** The auto-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /** The credential group */
    @Enumerated(EnumType.STRING)
    @Column(name = "user_group", nullable = false)
    private Group group;

    /** The credential's associated identity. */
    @ManyToOne
    @JoinColumn(name = "identity_uid", referencedColumnName = "uid")
    private Identity identity;

    /**
     * The default constructor of the {@link Credential} class (required by JPA).
     */
    public Credential() {
    }

    /**
     * The constructor of the {@link Credential} class.
     *
     * @param identity The identity to associate with this credential.
     */
    public Credential(Identity identity) {
        this.group = Group.USER;
        identity.addCredential(this);
    }

    /**
     * The constructor of the {@link Credential} class.
     *
     * @param identity The identity to associate with this credential.
     * @param group The credential group
     */
    public Credential(Identity identity, Group group) {
        this.group = group;
        identity.addCredential(this);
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
     * @return The credential group
     */
    public Group getGroup() {
        return group;
    }

    /**
     * @param group The credential group
     */
    public void setGroup(Group group) {
        this.group = group;
    }

    /**
     * @return The associated identity (may be null for invalid credentials).
     */
    public Identity getIdentity() {
        return identity;
    }

    /**
     * @param identity The associated identity.
     */
    public void setIdentity(Identity identity) {
        this.identity = identity;
    }

    @Override
    public String toString() {
        return "Credential{" +
                "id=" + id +
                ", group=" + group +
                ", identity=" + identity +
                '}';
    }
}
