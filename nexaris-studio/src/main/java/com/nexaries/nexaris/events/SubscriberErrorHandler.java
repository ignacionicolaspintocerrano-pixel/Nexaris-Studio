package com.nexaries.nexaris.events;

/** Se avisa a este manejador cuando un suscriptor falla al recibir un evento. */
@FunctionalInterface
public interface SubscriberErrorHandler {

    /**
     * @param event el evento que se estaba entregando
     * @param error la excepcion que lanzo el suscriptor
     */
    void handle(Event event, Exception error);
}
