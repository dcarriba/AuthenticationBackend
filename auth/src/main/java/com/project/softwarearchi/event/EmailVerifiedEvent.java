package com.project.softwarearchi.event;

import java.time.LocalDateTime;
import java.util.UUID;

public class EmailVerifiedEvent {
    private String eventId;
    private UUID userId;
    private LocalDateTime occurredAt;

    public EmailVerifiedEvent() {
        this.eventId = UUID.randomUUID().toString();
        this.occurredAt = LocalDateTime.now();
    }

    public EmailVerifiedEvent(UUID userId) {
        this();
        this.userId = userId;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
