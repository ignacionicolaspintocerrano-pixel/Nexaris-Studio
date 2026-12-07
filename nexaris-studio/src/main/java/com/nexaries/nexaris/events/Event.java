package com.nexaries.nexaris.events;

import java.time.Instant;
import java.util.Objects;

/**
 * Un evento que se publica en el {@link EventManager}.
 *
 * @param type      tipo del evento, por ejemplo {@code "modulo.cargado"} (no puede estar vacio)
 * @param source    quien lo publica (nombre del componente)
 * @param payload   datos opcionales que acompanan al evento (puede ser {@code null})
 * @param timestamp momento en que se creo el evento
 */
public record Event(String type, String source, Object payload, Instant timestamp) {

    /** Valida los datos al crear el evento. */
    public Event {
        Objects.requireNonNull(type, "type");
        if (type.isBlank()) {
            throw new IllegalArgumentException("El tipo de evento no puede estar vacio");
        }
        Objects.requireNonNull(timestamp, "timestamp");
        if (source == null) {
            source = "desconocido";
        }
    }

    /**
     * Crea un evento con la hora actual.
     *
     * @param type    tipo del evento
     * @param source  quien lo publica
     * @param payload datos opcionales
     * @return el evento creado
     */
    public static Event of(String type, String source, Object payload) {
        return new Event(type, source, payload, Instant.now());
    }
}
