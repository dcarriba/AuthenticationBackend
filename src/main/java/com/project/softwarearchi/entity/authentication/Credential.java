package com.project.softwarearchi.entity.authentication;

import com.project.softwarearchi.model.Group;
import jakarta.persistence.*;

import java.util.Objects;

/**
 * The {@link Credential} class represents "what" the user has, role/access definitions
 *
 */
@Entity
public class Credential {
    /** The auto-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Enumerated()
    @Column(name = "group_id", nullable = false)
    private Group group_id;

    /** The credential (username or email or etc.) provided by the user. */
    @Column(unique = true, nullable = false)
    private String credential;

    /** The credential's associated identity. */
    @ManyToOne
    @JoinColumn(name = "identity_uid", referencedColumnName = "uid")
    private Identity identity;

    /**
     * The constructor of the {@link Credential} class.
     */
    public Credential() {
    }

    /**
     * The constructor of the {@link Credential} class.
     *
     * @param credential The credential provided by the user.
     */
    public Credential(String credential) {
        this.credential = credential;
    }

    /**
     * The constructor of the {@link Credential} class.
     *
     * @param credential The credential provided by the user.
     * @param identity The identity to associate with this credential.
     */
    public Credential(String credential, Identity identity) {
        this.credential = credential;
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
     * @return The credential provided by the user.
     */
    public String getCredential() {
        return credential;
    }

    /**
     * @param credential The credential provided by the user.
     */
    public void setCredential(String credential) {
        this.credential = credential;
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

    public Group getGroup_id() {
        return group_id;
    }

    public void setGroup_id(Group group_id) {
        this.group_id = group_id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Credential that = (Credential) o;
        return Objects.equals(credential, that.credential);
    }

    @Override
    public int hashCode() {
        return credential != null ? credential.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Credential{" +
                "id=" + id +
                ", credential='" + credential + '\'' +
                '}';
    }
}
