package com.nexaries.nexaris.comm;

/** Error de entrega o suscripción del sistema de comunicación. */
public class CommunicationException extends Exception {
    public CommunicationException(String message) { super(message); }
    public CommunicationException(String message, Throwable cause) { super(message, cause); }
}
