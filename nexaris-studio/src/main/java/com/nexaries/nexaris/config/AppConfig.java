package com.nexaries.nexaris.config;

/**
 * Preferencias generales de Nexaris Studio. Se guardan como JSON.
 *
 * <p>Cada campo ya trae su valor predeterminado: si falta en el archivo JSON se usa ese valor.
 * Aqui NO se guardan secretos (contrasenas, claves); eso lo maneja el Security Manager.</p>
 */
public class AppConfig {

    /** Version actual del formato del archivo de configuracion. */
    public static final int CURRENT_VERSION = 1;

    /** Version del formato del archivo. */
    public int configVersion = CURRENT_VERSION;

    /** Idioma de la interfaz: {@code "es"} o {@code "en"}. */
    public String language = "es";

    /** Color de acento en formato hexadecimal, por ejemplo {@code "#2F80ED"} (azul). */
    public String accentColor = "#2F80ED";

    /** Ancho inicial de la ventana principal, en pixeles. */
    public int windowWidth = 1280;

    /** Alto inicial de la ventana principal, en pixeles. */
    public int windowHeight = 800;

    /** Si el panel de registros se muestra al iniciar. */
    public boolean showLogPanel = true;

    /** Tamano maximo de un archivo de registro, en kilobytes, antes de rotarlo. */
    public int logMaxFileKb = 1024;

    /** Cuantos archivos de registro viejos se conservan. */
    public int logMaxRotatedFiles = 5;

    /** Cuantos registros se guardan en memoria para el panel de registros. */
    public int logHistorySize = 1000;

    /** @return una copia independiente de esta configuracion */
    public AppConfig copy() {
        AppConfig other = new AppConfig();
        other.configVersion = configVersion;
        other.language = language;
        other.accentColor = accentColor;
        other.windowWidth = windowWidth;
        other.windowHeight = windowHeight;
        other.showLogPanel = showLogPanel;
        other.logMaxFileKb = logMaxFileKb;
        other.logMaxRotatedFiles = logMaxRotatedFiles;
        other.logHistorySize = logHistorySize;
        return other;
    }
}
