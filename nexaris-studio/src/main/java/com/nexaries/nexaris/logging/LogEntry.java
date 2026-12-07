package com.nexaries.nexaris.logging;

import java.time.Instant;

/**
 * Una linea del historial de registros.
 *
 * @param timestamp momento del registro
 * @param level     nivel
 * @param source    componente que lo genero
 * @param message   mensaje (siempre en una sola linea)
 */
public record LogEntry(Instant timestamp, LogLevel level, String source, String message) {

    /**
     * @return el registro como una linea de texto: {@code fecha [NIVEL] componente: mensaje}
     */
    public String format() {
        return timestamp + " [" + level.name() + "] " + source + ": " + message;
    }
}
