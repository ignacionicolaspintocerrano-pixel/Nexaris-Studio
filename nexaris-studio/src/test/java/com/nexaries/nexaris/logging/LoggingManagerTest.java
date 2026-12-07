package com.nexaries.nexaris.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas del Logging Manager. Usan una carpeta temporal que JUnit limpia sola. */
class LoggingManagerTest {

    @TempDir
    Path dir;

    @Test
    void escribeLosRegistrosEnElArchivo() throws Exception {
        LoggingManager log = new LoggingManager(dir, 1_000_000, 3, 100);

        log.info("Prueba", "hola");
        log.warn("Prueba", "cuidado");
        log.error("Prueba", "fallo", new IllegalStateException("boom"));

        List<String> lines = Files.readAllLines(dir.resolve("nexaris.log"));
        assertEquals(3, lines.size());
        assertTrue(lines.get(0).contains("[INFO] Prueba: hola"));
        assertTrue(lines.get(1).contains("[WARNING] Prueba: cuidado"));
        assertTrue(lines.get(2).contains("[ERROR] Prueba: fallo"));
        assertTrue(lines.get(2).contains("IllegalStateException"));
        assertTrue(lines.get(2).contains("boom"));
    }

    @Test
    void creaLaCarpetaSiNoExiste() throws Exception {
        Path nested = dir.resolve("a").resolve("b");
        LoggingManager log = new LoggingManager(nested, 1_000_000, 3, 100);
        log.info("Prueba", "hola");
        assertTrue(Files.exists(nested.resolve("nexaris.log")));
    }

    @Test
    void elHistorialEnMemoriaTieneUnLimite() throws Exception {
        LoggingManager log = new LoggingManager(dir, 1_000_000, 3, 5);

        for (int i = 0; i < 12; i++) {
            log.info("Prueba", "msg " + i);
        }

        List<LogEntry> history = log.getHistory();
        assertEquals(5, history.size());
        assertEquals("msg 7", history.get(0).message());
        assertEquals("msg 11", history.get(4).message());
    }

    @Test
    void losSaltosDeLineaNoPermitenFalsificarRegistros() throws Exception {
        LoggingManager log = new LoggingManager(dir, 1_000_000, 3, 100);

        log.info("Prueba", "linea1\nlinea2\r\nlinea3");

        assertEquals(1, Files.readAllLines(dir.resolve("nexaris.log")).size());
        assertEquals("linea1 linea2 linea3", log.getHistory().get(0).message());
    }

    @Test
    void avisaALosOyentesHastaQueSeQuitan() throws Exception {
        LoggingManager log = new LoggingManager(dir, 1_000_000, 3, 100);
        List<LogEntry> received = new ArrayList<>();
        java.util.function.Consumer<LogEntry> listener = received::add;
        log.addListener(listener);

        log.info("Prueba", "uno");
        log.removeListener(listener);
        log.info("Prueba", "dos");

        assertEquals(1, received.size());
        assertEquals("uno", received.get(0).message());
    }

    @Test
    void unOyenteQueFallaNoRompeElRegistro() throws Exception {
        LoggingManager log = new LoggingManager(dir, 1_000_000, 3, 100);
        log.addListener(entry -> {
            throw new IllegalStateException("oyente defectuoso");
        });

        log.info("Prueba", "sigue funcionando");

        assertEquals(1, log.getHistory().size());
        assertEquals(1, Files.readAllLines(dir.resolve("nexaris.log")).size());
    }

    @Test
    void rotaLosArchivosYRespetaElLimite() throws Exception {
        // Archivos de 300 bytes como maximo y 2 archivos viejos como maximo.
        LoggingManager log = new LoggingManager(dir, 300, 2, 100);

        for (int i = 0; i < 60; i++) {
            log.info("Prueba", "mensaje numero " + i);
        }

        assertTrue(Files.exists(dir.resolve("nexaris.log")));
        assertTrue(Files.exists(dir.resolve("nexaris.1.log")));
        assertTrue(Files.exists(dir.resolve("nexaris.2.log")));
        assertFalse(Files.exists(dir.resolve("nexaris.3.log")));
        try (Stream<Path> files = Files.list(dir)) {
            assertEquals(3, files.count());
        }
        // El archivo actual nunca supera el maximo (cada linea es mucho mas chica que 300 bytes).
        assertTrue(Files.size(dir.resolve("nexaris.log")) <= 300);
    }

    @Test
    void rechazaLimitesInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new LoggingManager(dir, 0, 3, 100));
        assertThrows(IllegalArgumentException.class, () -> new LoggingManager(dir, 1000, 0, 100));
        assertThrows(IllegalArgumentException.class, () -> new LoggingManager(dir, 1000, 3, 0));
    }

    @Test
    void siNoSePuedeCrearLaCarpetaFallaConIOException() throws Exception {
        Path file = dir.resolve("soy-un-archivo");
        Files.writeString(file, "x");
        assertThrows(IOException.class, () -> new LoggingManager(file.resolve("carpeta"), 1000, 3, 100));
    }

    @Test
    void rendimientoBasico() throws Exception {
        LoggingManager log = new LoggingManager(dir, 1_000_000, 3, 1000);

        int entries = 1_000;
        long start = System.nanoTime();
        for (int i = 0; i < entries; i++) {
            log.info("Rendimiento", "registro " + i);
        }
        long millis = (System.nanoTime() - start) / 1_000_000;

        assertEquals(entries, Files.readAllLines(dir.resolve("nexaris.log")).size());
        assertTrue(millis < 10_000, "1.000 registros tardaron " + millis + " ms (limite 10000 ms)");
    }
}
