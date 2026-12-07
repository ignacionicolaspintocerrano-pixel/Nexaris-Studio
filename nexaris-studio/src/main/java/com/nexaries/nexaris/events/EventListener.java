package com.nexaries.nexaris.events;

/**
 * Receptor de eventos. Se registra con {@link EventManager#subscribe(String, EventListener)}.
 * Si el metodo lanza una excepcion, el {@link EventManager} la captura y sigue con
 * los demas suscriptores.
 */
@FunctionalInterface
public interface EventListener {

    /**
     * Se llama cuando se publica un evento al que esta suscrito.
     *
     * @param event el evento recibido
     * @throws Exception cualquier error; sera capturado por el EventManager
     */
    void onEvent(Event event) throws Exception;
}
