package com.project.softwarearchi.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * The {@link Token} class represents the proof of authentication. It is used to verify authenticated sessions.
 */
@Entity
public class Token {
    /** The automatically generated token value. */
    @Id
    private String tokenValue;

    /** The token's associated identity. */
    @ManyToOne
    @JoinColumn(name = "identity_uid", referencedColumnName = "uid")
    private Identity identity;

    /** The token's creation time. */
    private LocalDateTime issuedAt;

    /** The token's expiration time. */
    private LocalDateTime expiresAt;

    /**
     * The constructor of the {@link Token} class.
     */
    public Token() {
    }

    /**
     * The constructor of the {@link Token} class.
     *
     * @param identity The unique identifier of the user the token will be attributed to.
     */
    public Token(Identity identity) {
        this.tokenValue = UUID.randomUUID().toString();
        this.identity = identity;
        this.issuedAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusHours(24);
    }

    /**
     * @return The automatically generated token value.
     */
    public String getTokenValue() {
        return tokenValue;
    }

    /**
     * @param tokenValue The automatically generated token value.
     */
    public void setTokenValue(String tokenValue) {
        this.tokenValue = tokenValue;
    }

    /**
     * @return The identity.
     */
    public Identity getIdentity() {
        return identity;
    }

    /**
     * @param identity The identity.
     */
    public void setIdentity(Identity identity) {
        this.identity = identity;
    }

    /**
     * @return The token's creation time.
     */
    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    /**
     * @param issuedAt The token's creation time.
     */
    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    /**
     * @return The token's expiration time.
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    /**
     * @param expiresAt The token's expiration time.
     */
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    /**
     * @return If the token is expired.
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * @return If the token is valid.
     */
    public boolean isValid() {
        return !isExpired();
    }

    @Override
    public String toString() {
        return "Token{" +
                "tokenValue='" + tokenValue + '\'' +
                ", identity=" + identity +
                ", issuedAt=" + issuedAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
