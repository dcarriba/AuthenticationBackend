package com.project.softwarearchi.model;

import java.util.Objects;

/**
 * The {@link Credential} class represents "what" the user provides for authentication. It contains a simple string
 * credential (e.g. username, email, etc.)
 */
public class Credential {
    /** The credential provided by the user (e.g. username, email, etc.) */
    private String credential;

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
                "credential='" + credential + '\'' +
                '}';
    }
}
