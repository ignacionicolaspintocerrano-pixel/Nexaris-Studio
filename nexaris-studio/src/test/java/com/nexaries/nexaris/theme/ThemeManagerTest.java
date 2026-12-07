package com.nexaries.nexaris.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ThemeManagerTest {
    @TempDir Path temp;
    @Test void exposesDarkAndLightModes() {
        assertEquals("Oscuro", ThemeMode.DARK.displayName());
        assertEquals("Claro", ThemeMode.LIGHT.displayName());
    }
    @Test void rejectsNullMode() {
        ThemeManager manager = new ThemeManager();
        assertThrows(NullPointerException.class, () -> manager.apply(null, null));
    }
    @Test void savesAndLoadsThemePreference() throws Exception {
        ThemeManager manager = new ThemeManager();
        manager.apply(ThemeMode.LIGHT, ThemeAccent.PURPLE, null);
        Path file = temp.resolve("appearance.json");
        manager.savePreference(file);
        ThemeManager restored = new ThemeManager();
        restored.loadPreferences(file);
        assertEquals(ThemeMode.LIGHT, restored.currentMode());
        assertEquals(ThemeAccent.PURPLE, restored.currentAccent());
    }

    @Test void readsLegacyModeOnlyPreference() throws Exception {
        Path file = temp.resolve("legacy-theme.txt");
        java.nio.file.Files.writeString(file, "LIGHT");
        ThemeManager restored = new ThemeManager();
        assertEquals(ThemeMode.LIGHT, restored.loadPreference(file));
        assertEquals(ThemeAccent.BLUE, restored.currentAccent());
    }
}
