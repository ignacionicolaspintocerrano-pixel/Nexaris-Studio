package com.nexaries.nexaris.security;

import java.time.Instant;
import java.util.Objects;

/** Registro mínimo de una decisión de seguridad; no almacena secretos ni contenido de archivos. */
public record AuditRecord(OperationRequest request, boolean approved, String reason, Instant decidedAt) {
    public AuditRecord(OperationRequest request, boolean approved, String reason) {
        this(Objects.requireNonNull(request), approved, reason, Instant.now());
    }
}
