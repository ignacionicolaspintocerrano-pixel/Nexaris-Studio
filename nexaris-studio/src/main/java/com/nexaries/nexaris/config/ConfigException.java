package com.nexaries.nexaris.config;

/** Error al leer, escribir o validar la configuracion. */
public class ConfigException extends Exception {

    private static final long serialVersionUID = 1L;

    /** @param message descripcion del problema */
    public ConfigException(String message) {
        super(message);
    }

    /**
     * @param message descripcion del problema
     * @param cause   causa original
     */
    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
