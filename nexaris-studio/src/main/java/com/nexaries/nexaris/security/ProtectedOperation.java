package com.nexaries.nexaris.security;

/** Operaciones clasificadas según el nivel de consentimiento requerido. */
public enum ProtectedOperation {
    READ(false), PREVIEW(false), CREATE(true), MODIFY(true), DELETE(true),
    OVERWRITE(true), EXECUTE(true), INSTALL(true), UPDATE(true), PUBLISH(true),
    SYNCHRONIZE(true), RESTORE(true);

    private final boolean confirmationRequired;
    ProtectedOperation(boolean confirmationRequired) { this.confirmationRequired = confirmationRequired; }
    public boolean requiresConfirmation() { return confirmationRequired; }
}
