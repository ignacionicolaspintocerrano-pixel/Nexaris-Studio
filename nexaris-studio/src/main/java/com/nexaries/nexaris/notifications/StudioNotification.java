package com.nexaries.nexaris.notifications;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Notificación inmutable del centro de eventos. */
public record StudioNotification(String id, String title, String message, NotificationLevel level,
                                 Instant createdAt, boolean read) {
    public StudioNotification {
        id = (id == null || id.isBlank()) ? UUID.randomUUID().toString() : id;
        if (title == null || title.isBlank()) throw new IllegalArgumentException("El título es obligatorio");
        if (message == null || message.isBlank()) throw new IllegalArgumentException("El mensaje es obligatorio");
        Objects.requireNonNull(level, "level");
        createdAt = createdAt == null ? Instant.now() : createdAt;
    }
    public StudioNotification markRead() { return new StudioNotification(id, title, message, level, createdAt, true); }
}
