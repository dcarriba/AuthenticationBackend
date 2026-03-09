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

    /**
     * The constructor of the {@link PasswordAuthority} class.
     *
     * @param identity The identity to associate with this authority.
     * @param password The password provided by the user.
     */
    public PasswordAuthority(Identity identity, String password) {
        super(identity);
        this.hashedPassword = hashPassword(password);
    }

    /**
     * @return The stored hashed password.
     */
    public String getHashedPassword() {
        return hashedPassword;
    }

    /**
     * @param password The password provided by the user.
     */
    public void setHashedPassword(String password) {
        this.hashedPassword = hashPassword(password);
    }

    /**
     * Hashes the password using SHA-256
     *
     * @param password The password provided by the user.
     * @return The hashed password.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Verifies if the provided password matches the stored hashed password.
     *
     * @param object The password to verify (must be a String).
     * @return if the provided password matches the stored hashed password.
     * @throws IllegalArgumentException if credentials is not a String.
     */
    @Override
    public boolean verify(Object object) {
        if (!(object instanceof String passwordToVerify)) {
            throw new IllegalArgumentException("Password credentials must be a String");
        }
        String hashedInput = hashPassword(passwordToVerify);
        return hashedInput.equals(this.hashedPassword);
    }

    @Override
    public String toString() {
        return "PasswordAuthority{" +
                "hashedPassword='" + hashedPassword + '\'' +
                '}';
    }
}
