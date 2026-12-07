package com.nexaries.nexaris.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Revisa que los valores de una {@link AppConfig} sean validos. */
public final class ConfigValidator {

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    private static final Set<String> LANGUAGES = Set.of("es", "en");

    private ConfigValidator() {
    }

    /**
     * Revisa una configuracion sin modificarla.
     *
     * @param config configuracion a revisar
     * @return lista de problemas encontrados (vacia si todo esta bien)
     */
    public static List<String> validate(AppConfig config) {
        return sanitize(config.copy());
    }

    /**
     * Reemplaza por su valor predeterminado cada campo invalido.
     *
     * @param config configuracion a corregir (se modifica)
     * @return descripcion de cada correccion hecha (vacia si no hubo que corregir nada)
     */
    public static List<String> sanitize(AppConfig config) {
        AppConfig defaults = new AppConfig();
        List<String> problems = new ArrayList<>();

        if (config.configVersion < 1) {
            problems.add("configVersion invalido (" + config.configVersion + "); se uso " + defaults.configVersion);
            config.configVersion = defaults.configVersion;
        }
        if (config.language == null || !LANGUAGES.contains(config.language)) {
            problems.add("language invalido (" + config.language + "); se uso '" + defaults.language + "'");
            config.language = defaults.language;
        }
        if (config.accentColor == null || !HEX_COLOR.matcher(config.accentColor).matches()) {
            problems.add("accentColor invalido (" + config.accentColor + "); se uso " + defaults.accentColor);
            config.accentColor = defaults.accentColor;
        }
        if (config.windowWidth < 640 || config.windowWidth > 7680) {
            problems.add("windowWidth fuera de rango (" + config.windowWidth + "); se uso " + defaults.windowWidth);
            config.windowWidth = defaults.windowWidth;
        }
        if (config.windowHeight < 480 || config.windowHeight > 4320) {
            problems.add("windowHeight fuera de rango (" + config.windowHeight + "); se uso " + defaults.windowHeight);
            config.windowHeight = defaults.windowHeight;
        }
        if (config.logMaxFileKb < 64 || config.logMaxFileKb > 102_400) {
            problems.add("logMaxFileKb fuera de rango (" + config.logMaxFileKb + "); se uso " + defaults.logMaxFileKb);
            config.logMaxFileKb = defaults.logMaxFileKb;
        }
        if (config.logMaxRotatedFiles < 1 || config.logMaxRotatedFiles > 50) {
            problems.add("logMaxRotatedFiles fuera de rango (" + config.logMaxRotatedFiles + "); se uso "
                    + defaults.logMaxRotatedFiles);
            config.logMaxRotatedFiles = defaults.logMaxRotatedFiles;
        }
        if (config.logHistorySize < 100 || config.logHistorySize > 100_000) {
            problems.add("logHistorySize fuera de rango (" + config.logHistorySize + "); se uso "
                    + defaults.logHistorySize);
            config.logHistorySize = defaults.logHistorySize;
        }
        return problems;
    }
}
