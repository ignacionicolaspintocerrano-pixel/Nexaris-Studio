package com.nexaries.nexaris.comm;

import com.google.gson.JsonObject;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Mensaje inmutable y versionado intercambiado entre componentes locales. */
public record MessageEnvelope(
        int schemaVersion,
        String messageId,
        String source,
        String target,
        String type,
        Instant createdAt,
        JsonObject payload) {

    public static final int CURRENT_SCHEMA_VERSION = 1;

    public MessageEnvelope {
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw new IllegalArgumentException("Versión de mensaje no compatible: " + schemaVersion);
        }
        messageId = requireText(messageId, "messageId");
        source = requireText(source, "source");
        target = requireText(target, "target");
        type = requireText(type, "type");
        Objects.requireNonNull(createdAt, "createdAt");
        payload = payload == null ? new JsonObject() : payload.deepCopy();
    }

    public static MessageEnvelope create(String source, String target, String type, JsonObject payload) {
        return new MessageEnvelope(CURRENT_SCHEMA_VERSION, UUID.randomUUID().toString(),
                source, target, type, Instant.now(), payload);
    }

    @Override
    public JsonObject payload() {
        return payload.deepCopy();
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) throw new IllegalArgumentException(field + " no puede estar vacío");
        return value.trim();
    }
}
