package com.nexaries.nexaris.launcher;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nexaries.nexaris.diagnostics.CrashDiagnosticsManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** Pruebas del Application Launcher (no abren ninguna ventana). */
class ApplicationLauncherTest {

    @Test
    void nombreYVersionNoEstanVacios() {
        assertFalse(ApplicationLauncher.NAME.isBlank());
        assertFalse(ApplicationLauncher.VERSION.isBlank());
    }

    @Test
    void elNombreDelProductoEsNexarisStudio() {
        assertEquals("Nexaris Studio", ApplicationLauncher.NAME);
    }

    @Test
    void laVersionTieneFormatoMajorMinorPatch() {
        assertTrue(ApplicationLauncher.VERSION.matches("\\d+\\.\\d+\\.\\d+"),
                "La version debe tener formato X.Y.Z: " + ApplicationLauncher.VERSION);
    }

    @Test
    void flatLafActivadoDevuelveTrueSinAviso() {
        List<String> avisos = new ArrayList<>();
        assertTrue(ApplicationLauncher.configureLookAndFeel(() -> true, avisos::add));
        assertTrue(avisos.isEmpty());
    }

    @Test
    void siFlatLafLanzaUnErrorSeRecuperaYSeAvisa() {
        List<String> avisos = new ArrayList<>();
        boolean activo = ApplicationLauncher.configureLookAndFeel(
                () -> { throw new IllegalStateException("fallo simulado"); }, avisos::add);
        assertFalse(activo);
        assertEquals(1, avisos.size());
        assertTrue(avisos.get(0).contains("FlatLaf"));
        assertTrue(avisos.get(0).contains("IllegalStateException"));
    }

    @Test
    void siFlatLafNoQuedaActivoSeRecuperaYSeAvisa() {
        List<String> avisos = new ArrayList<>();
        assertFalse(ApplicationLauncher.configureLookAndFeel(() -> false, avisos::add));
        assertEquals(1, avisos.size());
    }

    @Test
    void startInterfaceDevuelveTrueSiTodoFunciona() {
        List<String> mensajes = new ArrayList<>();
        assertTrue(ApplicationLauncher.startInterface(() -> { }, mensajes::add));
        assertTrue(mensajes.isEmpty());
    }

    @Test
    void startInterfaceInformaElFalloYLoRegistraEnDiagnosticos() {
        List<String> mensajes = new ArrayList<>();
        boolean inicio = ApplicationLauncher.startInterface(
                () -> { throw new IllegalStateException("password=hunter2"); }, mensajes::add);
        assertFalse(inicio);
        assertEquals(1, mensajes.size());
        String mensaje = mensajes.get(0);
        assertTrue(mensaje.contains(ApplicationLauncher.NAME));
        assertTrue(mensaje.contains(ApplicationLauncher.VERSION));
        assertTrue(mensaje.contains("IllegalStateException"));
        assertFalse(mensaje.contains("hunter2"));
        assertTrue(CrashDiagnosticsManager.hasCapturedCrash());
    }

    @Test
    void elFalloDeInicioTerminaAunqueElAvisoTambienFalle() {
        assertDoesNotThrow(() -> ApplicationLauncher.reportStartupFailure(
                new IllegalStateException("fallo simulado"),
                texto -> { throw new IllegalStateException("el aviso tambien fallo"); }));
    }

    @Test
    void elManejadorRegistraElErrorYLoPasaAlManejadorAnterior() {
        AtomicReference<Throwable> recibido = new AtomicReference<>();
        Thread.UncaughtExceptionHandler manejador = ApplicationLauncher.createUncaughtExceptionHandler(
                (hilo, error) -> recibido.set(error));
        IllegalArgumentException error = new IllegalArgumentException("token=private-value");
        manejador.uncaughtException(Thread.currentThread(), error);
        assertSame(error, recibido.get());
        assertTrue(CrashDiagnosticsManager.hasCapturedCrash());
    }
}