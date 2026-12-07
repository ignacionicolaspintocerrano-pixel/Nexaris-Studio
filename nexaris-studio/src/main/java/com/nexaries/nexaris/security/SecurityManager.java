package com.nexaries.nexaris.security;

import java.util.Objects;
import java.util.function.Consumer;

/** Puerta central de consentimiento. No ejecuta la operación: solo autoriza o deniega. */
public final class SecurityManager {
    private final ConfirmationProvider confirmationProvider;
    private final Consumer<AuditRecord> auditSink;

    public SecurityManager(ConfirmationProvider confirmationProvider, Consumer<AuditRecord> auditSink) {
        this.confirmationProvider = Objects.requireNonNull(confirmationProvider, "confirmationProvider");
        this.auditSink = Objects.requireNonNull(auditSink, "auditSink");
    }

    public OperationDecision evaluate(OperationRequest request) {
        Objects.requireNonNull(request, "request");
        boolean approved;
        String reason;
        if (!request.operation().requiresConfirmation()) {
            approved = true;
            reason = "Operación de lectura/vista previa";
        } else {
            approved = confirmationProvider.confirm(request);
            reason = approved ? "Confirmación explícita recibida" : "El usuario no autorizó la operación";
        }
        auditSink.accept(new AuditRecord(request, approved, reason));
        return approved ? OperationDecision.approve(reason) : OperationDecision.deny(reason);
    }
}
