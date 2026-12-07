package com.nexaries.nexaris.security;

/** Resultado de la evaluación; una operación protegida nunca se aprueba implícitamente. */
public record OperationDecision(boolean approved, String reason) {
    public OperationDecision {
        if (reason == null || reason.isBlank()) reason = approved ? "Aprobada" : "Rechazada";
    }
    public static OperationDecision approve(String reason) { return new OperationDecision(true, reason); }
    public static OperationDecision deny(String reason) { return new OperationDecision(false, reason); }
}
