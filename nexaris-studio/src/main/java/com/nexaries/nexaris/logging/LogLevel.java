package com.nexaries.nexaris.logging;

/** Niveles de importancia de un registro. */
public enum LogLevel {
    /** Informacion normal de funcionamiento. */
    INFO,
    /** Algo inesperado que no impide seguir. */
    WARNING,
    /** Un error que impidio completar una accion. */
    ERROR
}
