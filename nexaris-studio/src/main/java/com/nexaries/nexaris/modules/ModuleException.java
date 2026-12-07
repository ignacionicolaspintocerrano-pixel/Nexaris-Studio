package com.nexaries.nexaris.modules;

/** Error controlado durante la carga o descarga de un modulo. */
public class ModuleException extends Exception {
    public ModuleException(String message) { super(message); }
    public ModuleException(String message, Throwable cause) { super(message, cause); }
}
