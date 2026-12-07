package com.nexaries.nexaris.events;

/**
 * Comprobante de una suscripcion. Sirve para cancelarla con {@link #cancel()}.
 */
public final class Subscription {

    private final EventManager manager;
    private final String eventType;
    private final EventListener listener;

    Subscription(EventManager manager, String eventType, EventListener listener) {
        this.manager = manager;
        this.eventType = eventType;
        this.listener = listener;
    }

    /** @return el tipo de evento al que esta suscrito (o {@code "*"} para todos) */
    public String eventType() {
        return eventType;
    }

    EventListener listener() {
        return listener;
    }

    /** Cancela la suscripcion; el receptor deja de recibir eventos. */
    public void cancel() {
        manager.unsubscribe(this);
    }
}
