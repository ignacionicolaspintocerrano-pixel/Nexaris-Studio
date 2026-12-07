package com.nexaries.nexaris.accessibility;

import java.awt.Color;
import java.awt.Font;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.UIDefaults;
import javax.swing.UIManager;

/** Ajustes globales Swing de legibilidad, con restauración de los valores originales. */
public final class AccessibilityManager {
    private static final Map<String, Color> HIGH_CONTRAST = Map.of(
            "Panel.background", Color.BLACK,
            "Label.foreground", Color.WHITE,
            "TextField.background", Color.BLACK,
            "TextField.foreground", Color.WHITE,
            "TextArea.background", Color.BLACK,
            "TextArea.foreground", Color.WHITE,
            "Button.background", Color.BLACK,
            "Button.foreground", Color.YELLOW
    );
    private static final Set<String> EXTRA_HIGH_CONTRAST = Set.of("Component.focusWidth");

    private final Map<Object, Font> originalFonts = new LinkedHashMap<>();
    private final Map<String, Object> originalContrastValues = new LinkedHashMap<>();
    private final Set<String> originallyMissingContrastKeys = new LinkedHashSet<>();
    private boolean fontsCaptured;
    private boolean contrastCaptured;

    /** Aplica una escala sobre cada fuente original, evitando acumular escalados. */
    public void applyTextScale(float factor) {
        if (!Float.isFinite(factor) || factor < 0.8f || factor > 1.8f) {
            throw new IllegalArgumentException("La escala debe estar entre 0.8 y 1.8");
        }
        UIDefaults defaults = UIManager.getDefaults();
        captureOriginalFonts(defaults);
        for (Map.Entry<Object, Font> entry : originalFonts.entrySet()) {
            Font original = entry.getValue();
            defaults.put(entry.getKey(), original.deriveFont(Math.max(9f, original.getSize2D() * factor)));
        }
    }

    /** Activa el alto contraste o restaura exactamente los valores previos del Look & Feel. */
    public void applyHighContrast(boolean enabled) {
        UIDefaults defaults = UIManager.getDefaults();
        if (enabled) {
            captureOriginalContrast(defaults);
            HIGH_CONTRAST.forEach(defaults::put);
            defaults.put("Component.focusWidth", 2);
            return;
        }
        if (!contrastCaptured) return;
        for (String key : allContrastKeys()) {
            if (originallyMissingContrastKeys.contains(key)) {
                defaults.remove(key);
            } else {
                defaults.put(key, originalContrastValues.get(key));
            }
        }
        originalContrastValues.clear();
        originallyMissingContrastKeys.clear();
        contrastCaptured = false;
    }

    private void captureOriginalFonts(UIDefaults defaults) {
        if (fontsCaptured) return;
        // Enumerar keys() (incluye valores heredados del Look & Feel) y resolver
        // LazyValue/ActiveValue antes de guardar la fuente original.
        Enumeration<?> keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            captureFont(defaults, key);
        }
        // Asegura la fuente principal aunque el Look & Feel la exponga mediante
        // una tabla de defaults diferida o una implementación personalizada.
        captureFont(defaults, "Label.font");
        fontsCaptured = true;
    }

    private void captureFont(UIDefaults defaults, Object key) {
        try {
            Object value = defaults.get(key);
            if (value instanceof Font font) originalFonts.put(key, font);
        } catch (RuntimeException ignored) {
            // Una entrada defectuosa del Look & Feel no debe impedir escalar las demás.
        }
    }

    private void captureOriginalContrast(UIDefaults defaults) {
        if (contrastCaptured) return;
        for (String key : allContrastKeys()) {
            // UIManager.get() consulta también los valores heredados del Look & Feel.
            // UIDefaults.containsKey() puede devolver false para esas entradas,
            // aunque UIManager.get(key) sí devuelva un valor válido.
            Object value = UIManager.get(key);
            if (value != null) {
                originalContrastValues.put(key, value);
            } else {
                originallyMissingContrastKeys.add(key);
            }
        }
        contrastCaptured = true;
    }

    private static Set<String> allContrastKeys() {
        Set<String> keys = new LinkedHashSet<>(HIGH_CONTRAST.keySet());
        keys.addAll(EXTRA_HIGH_CONTRAST);
        return keys;
    }
}
