package com.project.softwarearchi.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * The {@link Token} class represents the proof of authentication. It is used to verify authenticated sessions.
 */
public class Token {
    /** The automatically generated token value. */
    private String tokenValue;
    /** The unique identifier of the user this token was attributed to. */
    private UUID uid;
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
     * @param uid The unique identifier of the user the token will be attributed to.
     */
    public Token(UUID uid) {
        this.tokenValue = UUID.randomUUID().toString();
        this.uid = uid;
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
     * @return The unique identifier of the user this token was attributed to.
     */
    public UUID getUid() {
        return uid;
    }

    /**
     * @param uid The unique identifier of the user this token was attributed to.
     */
    public void setUid(UUID uid) {
        this.uid = uid;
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
                ", uid=" + uid +
                ", issuedAt=" + issuedAt +
                ", expiresAt=" + expiresAt +
                '}';
    }
}
