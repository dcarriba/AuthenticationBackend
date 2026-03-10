package com.project.notification.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Représentation locale de l'événement publié par le service auth.
 * Doit correspondre exactement à la structure JSON sérialisée par auth.
 */
public class UserRegisteredEvent {

    private String eventId;
    private UUID userId;
    private String email;
    private String tokenId;
    private String tokenClear;
    private LocalDateTime occurredAt;

    public UserRegisteredEvent() {}

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTokenId() { return tokenId; }
    public void setTokenId(String tokenId) { this.tokenId = tokenId; }

    public String getTokenClear() { return tokenClear; }
    public void setTokenClear(String tokenClear) { this.tokenClear = tokenClear; }

    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
}
