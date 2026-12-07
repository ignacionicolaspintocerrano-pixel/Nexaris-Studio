package com.nexaries.nexaris.launcher;

import com.formdev.flatlaf.FlatDarkLaf;
import com.nexaries.nexaris.diagnostics.CrashDiagnosticsManager;
import com.nexaries.nexaris.ui.MainWindow;
import java.awt.GraphicsEnvironment;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de Nexaris Studio.
 * Inicializa el tema visual y muestra la ventana principal de forma controlada.
 */
public final class ApplicationLauncher {

    public static final String NAME = "Nexaris Studio";
    public static final String VERSION = "1.0.0";

    private static final int STARTUP_FAILURE_EXIT_CODE = 1;

    private ApplicationLauncher() {
    }

    /**
     * Inicia la interfaz de escritorio.
     *
     * @param args argumentos de linea de comandos (reservados para futuras funciones)
     */
    public static void main(String[] args) {
        try {
            Thread.setDefaultUncaughtExceptionHandler(
                    createUncaughtExceptionHandler(Thread.getDefaultUncaughtExceptionHandler()));
            configureLookAndFeel(ApplicationLauncher::applyFlatLaf, ApplicationLauncher::printWarning);
            SwingUtilities.invokeLater(() -> {
                if (!startInterface(ApplicationLauncher::showMainWindow, ApplicationLauncher::showStartupError)) {
                    System.exit(STARTUP_FAILURE_EXIT_CODE);
                }
            });
        } catch (Throwable error) {
            reportStartupFailure(error, ApplicationLauncher::showStartupError);
            System.exit(STARTUP_FAILURE_EXIT_CODE);
        }
    }

    /**
     * Crea el manejador de errores inesperados: los registra en el sistema de diagnosticos
     * y luego los pasa al manejador anterior (o los imprime si no habia uno).
     */
    static Thread.UncaughtExceptionHandler createUncaughtExceptionHandler(
            Thread.UncaughtExceptionHandler previousHandler) {
        return (thread, error) -> {
            recordError(thread, error);
            if (previousHandler != null) previousHandler.uncaughtException(thread, error);
            else error.printStackTrace(System.err);
        };
    }

    /**
     * Intenta activar FlatLaf. Si falla, avisa y deja el tema predeterminado de Swing.
     *
     * @param flatLafSetup accion que activa FlatLaf y devuelve true si quedo activo
     * @param warningSink  destino del aviso cuando FlatLaf no se pudo activar
     * @return true si FlatLaf quedo activo; false si se uso el tema predeterminado
     */
    static boolean configureLookAndFeel(BooleanSupplier flatLafSetup, Consumer<String> warningSink) {
        String reason;
        try {
            if (flatLafSetup.getAsBoolean()) return true;
            reason = "FlatLaf no quedo activo";
        } catch (RuntimeException | LinkageError error) {
            reason = error.getClass().getSimpleName() + ": " + error.getMessage();
        }
        warningSink.accept("No se pudo activar FlatLaf; se usara el tema predeterminado. Motivo: " + reason);
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        return false;
    }

    /**
     * Ejecuta el inicio de la interfaz. Si algo falla, lo registra, avisa al usuario
     * y devuelve false para que el llamador cierre la aplicacion.
     */
    static boolean startInterface(Runnable interfaceStarter, Consumer<String> userNotifier) {
        try {
            interfaceStarter.run();
            return true;
        } catch (Throwable error) {
            reportStartupFailure(error, userNotifier);
            return false;
        }
    }

    /**
     * Registra un fallo de inicio y muestra un mensaje claro.
     *
     * @return el mensaje que se le mostro al usuario
     */
    static String reportStartupFailure(Throwable error, Consumer<String> userNotifier) {
        if (recordError(Thread.currentThread(), error)) {
            printDiagnosticReport(error);
        } else {
            error.printStackTrace(System.err);
        }
        String message = buildStartupFailureMessage(error);
        try {
            userNotifier.accept(message);
        } catch (RuntimeException notifierFailure) {
            System.err.println(message);
        }
        return message;
    }

    /** Mensaje para el usuario: indica el tipo de error pero no su detalle, que puede contener datos sensibles. */
    static String buildStartupFailureMessage(Throwable error) {
        return NAME + " " + VERSION + " no pudo iniciarse.\n\n"
                + "Motivo: " + error.getClass().getName() + "\n\n"
                + "El informe tecnico (con datos sensibles ocultos) se mostro en la consola.";
    }

    /** Registra el error en CrashDiagnosticsManager sin dejar que un fallo del registro tape el error original. */
    static boolean recordError(Thread thread, Throwable error) {
        try {
            CrashDiagnosticsManager.recordUncaughtException(thread, error);
            return true;
        } catch (RuntimeException | LinkageError failure) {
            System.err.println("No se pudo registrar el error en diagnosticos: " + failure.getMessage());
            return false;
        }
    }

    private static void printDiagnosticReport(Throwable error) {
        try {
            System.err.println(new CrashDiagnosticsManager().createCurrentReport());
        } catch (RuntimeException failure) {
            error.printStackTrace(System.err);
        }
    }

    private static boolean applyFlatLaf() {
        FlatDarkLaf.setup();
        return UIManager.getLookAndFeel() instanceof FlatDarkLaf;
    }

    private static void printWarning(String message) {
        System.err.println(message);
    }

    private static void showMainWindow() {
        MainWindow window = new MainWindow(NAME, VERSION);
        window.setVisible(true);
    }

    private static void showStartupError(String message) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println(message);
            return;
        }
        JOptionPane.showMessageDialog(null, message, NAME, JOptionPane.ERROR_MESSAGE);
    }
}