package com.project.softwarearchi.entity.authority;

import com.project.softwarearchi.entity.Identity;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@Entity
@DiscriminatorValue("PASSWORD")
public class PasswordAuthority extends Authority {
    /** The stored hashed password. */
    private String hashedPassword;

    /**
     * The default constructor of the {@link PasswordAuthority} class.
     */
    public PasswordAuthority() {
        super();
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * The constructor of the {@link PasswordAuthority} class.
     *
     * @param identity The identity to associate with this authority.
     * @param hashedPassword .
     */
    public PasswordAuthority(Identity identity, String hashedPassword) {
        super(identity);
        this.hashedPassword = hashedPassword;
    }

    @Override
    public String toString() {
        return "PasswordAuthority{" +
                "hashedPassword='" + hashedPassword + '\'' +
                '}';
    }
}
