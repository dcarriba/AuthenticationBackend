package com.project.softwarearchi.entity.authentication;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * The {@link Authority} class represents "how" to authenticate. It contains the password and provides password hashing
 * and verification.
 */
@Entity
public class Authority {
    /** The auto-generated primary key. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    /** The stored hashed password. */
    private String hashedPassword;

    /**
     * The constructor of the {@link Authority} class.
     */
    public Authority() {
    }

    /**
     * The constructor of the {@link Authority} class.
     *
     * @param password The password provided by the user.
     */
    public Authority(String password) {
        this.hashedPassword = hashPassword(password);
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
     * @param passwordToVerify password to verify.
     * @return if the provided password matches the stored hashed password.
     */
    public boolean verifyPassword(String passwordToVerify) {
        String hashedInput = hashPassword(passwordToVerify);
        return hashedInput.equals(this.hashedPassword);
    }

    @Override
    public String toString() {
        return "Authority{" +
                "hashedPassword='" + hashedPassword + '\'' +
                '}';
    }
}
