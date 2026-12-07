package com.nexaries.nexaris.i18n;

import java.util.Locale;
import java.util.Map;

/** Diccionario pequeño y extensible para textos compartidos de la plataforma. */
public final class LocalizationManager {
    private static final Map<String, Map<String,String>> TEXT = Map.of(
        "es", Map.of("app.ready","Nexaris Studio está listo","file.open","Abrir archivo","project.open","Abrir proyecto","help.title","Centro de ayuda","settings","Configuración"),
        "en", Map.of("app.ready","Nexaris Studio is ready","file.open","Open file","project.open","Open project","help.title","Help Center","settings","Settings")
    );
    private Locale locale = Locale.forLanguageTag("es");
    public void setLocale(Locale value) { locale = value == null ? Locale.forLanguageTag("es") : value; }
    public Locale locale() { return locale; }
    public String text(String key) { return TEXT.getOrDefault(locale.getLanguage(), TEXT.get("es")).getOrDefault(key, key); }
    public java.util.Set<String> supportedLanguages() { return TEXT.keySet(); }
}
