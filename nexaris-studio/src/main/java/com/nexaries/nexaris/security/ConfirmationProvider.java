package com.nexaries.nexaris.security;

/** Adaptador para pedir confirmación explícita a la interfaz. */
@FunctionalInterface
public interface ConfirmationProvider {
    boolean confirm(OperationRequest request);
}
