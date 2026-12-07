package com.nexaries.nexaris.theme;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Window;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Gestiona tema, acento visual y preferencias persistentes de Swing. */
public final class ThemeManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private ThemeMode currentMode = ThemeMode.DARK;
    private ThemeAccent currentAccent = ThemeAccent.BLUE;
    private final CopyOnWriteArrayList<BiConsumer<ThemeMode, ThemeAccent>> listeners = new CopyOnWriteArrayList<>();

    public ThemeMode currentMode() { return currentMode; }
    public ThemeAccent currentAccent() { return currentAccent; }

    public void apply(ThemeMode mode, Component anchor) throws ThemeException {
        apply(mode, currentAccent, anchor);
    }

    public void apply(ThemeMode mode, ThemeAccent accent, Component anchor) throws ThemeException {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(accent, "accent");
        try {
            UIManager.setLookAndFeel(mode.lookAndFeelClass());
            currentMode = mode;
            currentAccent = accent;
            Color color = accent.color();
            UIManager.put("Component.focusColor", color);
            UIManager.put("Component.accentColor", color);
            UIManager.put("ProgressBar.foreground", color);
            UIManager.put("Slider.thumbColor", color);
            for (Window window : Window.getWindows()) SwingUtilities.updateComponentTreeUI(window);
            if (anchor != null) anchor.repaint();
            for (BiConsumer<ThemeMode, ThemeAccent> listener : listeners) {
                try { listener.accept(mode, accent); } catch (RuntimeException ignored) { }
            }
        } catch (Exception error) {
            throw new ThemeException("No se pudo aplicar el tema " + mode.displayName(), error);
        }
    }

    public AutoCloseable addListener(BiConsumer<ThemeMode, ThemeAccent> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
        return () -> listeners.remove(listener);
    }

    public void savePreference(Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        Path target = file.toAbsolutePath().normalize();
        if (target.getParent() != null) Files.createDirectories(target.getParent());
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.writeString(temp, GSON.toJson(new Preferences(currentMode.name(), currentAccent.name())), StandardCharsets.UTF_8);
        try { Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (IOException unsupported) { Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING); }
    }

    public ThemeMode loadPreference(Path file) throws IOException {
        loadPreferences(file);
        return currentMode;
    }

    public void loadPreferences(Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        if (!Files.exists(file)) return;
        String raw = Files.readString(file, StandardCharsets.UTF_8).trim();
        try {
            if (raw.startsWith("{")) {
                Preferences prefs = GSON.fromJson(raw, Preferences.class);
                if (prefs == null || prefs.mode == null) throw new IllegalArgumentException("Falta el modo");
                currentMode = ThemeMode.valueOf(prefs.mode);
                currentAccent = prefs.accent == null ? ThemeAccent.BLUE : ThemeAccent.valueOf(prefs.accent);
            } else {
                // Compatibilidad con preferencias antiguas que guardaban solo DARK/LIGHT.
                currentMode = ThemeMode.valueOf(raw);
                currentAccent = ThemeAccent.BLUE;
            }
        } catch (RuntimeException ex) {
            throw new IOException("Preferencia de apariencia inválida: " + file, ex);
        }
    }

    private record Preferences(String mode, String accent) { }
}
