package com.nexaries.nexaris.comm;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.time.Instant;

/** Codificación JSON estable para mensajes internos. */
public final class MessageCodec {
    private final Gson gson = new GsonBuilder().disableHtmlEscaping().create();

    public String encode(MessageEnvelope message) {
        if (message == null) throw new IllegalArgumentException("El mensaje no puede ser null");

        // No serializar directamente el record: Gson intentaría inspeccionar
        // los campos privados internos de java.time.Instant mediante reflexión.
        WireMessage wire = new WireMessage();
        wire.schemaVersion = message.schemaVersion();
        wire.messageId = message.messageId();
        wire.source = message.source();
        wire.target = message.target();
        wire.type = message.type();
        wire.createdAt = message.createdAt().toString();
        wire.payload = message.payload();
        return gson.toJson(wire);
    }

    public MessageEnvelope decode(String json) {
        if (json == null || json.isBlank()) throw new IllegalArgumentException("El JSON está vacío");
        try {
            WireMessage wire = gson.fromJson(json, WireMessage.class);
            if (wire == null || wire.createdAt == null) {
                throw new IllegalArgumentException("Mensaje incompleto");
            }
            return new MessageEnvelope(wire.schemaVersion, wire.messageId, wire.source,
                    wire.target, wire.type, Instant.parse(wire.createdAt), wire.payload);
        } catch (JsonParseException | java.time.DateTimeException ex) {
            throw new IllegalArgumentException("JSON de mensaje inválido", ex);
        }
    }

    /** DTO de transporte: los tipos temporales se representan como texto ISO-8601. */
    private static final class WireMessage {
        int schemaVersion;
        String messageId;
        String source;
        String target;
        String type;
        String createdAt;
        com.google.gson.JsonObject payload;
    }
}
