package com.nexaries.nexaris.launcher;

import com.formdev.flatlaf.FlatDarkLaf;
import com.nexaries.nexaris.ui.MainWindow;
import com.nexaries.nexaris.diagnostics.CrashDiagnosticsManager;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de Nexaris Studio.
 * Inicializa el tema visual y muestra la ventana principal.
 */
public final class ApplicationLauncher {

    public static final String NAME = "Nexaris Studio";
    public static final String VERSION = "1.0.0";

    private ApplicationLauncher() {
    }

    /**
     * Inicia la interfaz de escritorio.
     *
     * @param args argumentos de linea de comandos (reservados para futuras funciones)
     */
    public static void main(String[] args) {
        Thread.UncaughtExceptionHandler previousHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            CrashDiagnosticsManager.recordUncaughtException(thread, error);
            if (previousHandler != null) previousHandler.uncaughtException(thread, error);
            else error.printStackTrace(System.err);
        });
        try {
            FlatDarkLaf.setup();
        } catch (RuntimeException error) {
            System.err.println("No se pudo activar FlatLaf; se usara el tema predeterminado: "
                    + error.getMessage());
            UIManager.put("swing.boldMetal", Boolean.FALSE);
        }

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(NAME, VERSION);
            window.setVisible(true);
        });
    }
}
