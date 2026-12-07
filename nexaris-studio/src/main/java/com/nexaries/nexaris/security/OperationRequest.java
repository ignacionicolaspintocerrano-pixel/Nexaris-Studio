package com.nexaries.nexaris.security;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Descripción auditable de una operación solicitada por un módulo. */
public record OperationRequest(String id, String moduleId, ProtectedOperation operation,
                               String description, String target, Instant requestedAt) {
    public OperationRequest {
        id = text(id, "id"); moduleId = text(moduleId, "moduleId");
        Objects.requireNonNull(operation, "operation");
        description = text(description, "description");
        target = target == null ? "(sin destino)" : target;
        Objects.requireNonNull(requestedAt, "requestedAt");
    }
    public static OperationRequest create(String moduleId, ProtectedOperation operation,
                                          String description, String target) {
        return new OperationRequest(UUID.randomUUID().toString(), moduleId, operation,
                description, target, Instant.now());
    }
    private static String text(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " no puede estar vacío");
        return value.trim();
    }
}
