package com.nexaries.nexaris.logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Registro de eventos de Nexaris Studio.
 *
 * <ul>
 *   <li>Escribe cada registro en {@code nexaris.log} dentro de la carpeta indicada.</li>
 *   <li>Mantiene en memoria un historial de los ultimos registros (para el panel de registros).</li>
 *   <li>Rota los archivos: cuando {@code nexaris.log} supera el tamano maximo pasa a
 *       {@code nexaris.1.log}, el anterior a {@code nexaris.2.log}, y asi hasta el limite;
 *       el mas viejo se elimina (solo archivos de registro propios de la aplicacion).</li>
 *   <li>Los saltos de linea de los mensajes se reemplazan por espacios, para que nadie
 *       pueda falsificar lineas de registro.</li>
 * </ul>
 *
 * <p>Si no se puede escribir el archivo, el programa no se detiene: el error se muestra en
 * la consola de errores y el registro igual queda en el historial en memoria.</p>
 */
public final class LoggingManager {

    /** Nombre base de los archivos de registro. */
    public static final String BASE_NAME = "nexaris";

    private final Path logDir;
    private final long maxFileBytes;
    private final int maxRotatedFiles;
    private final int historySize;

    private final Deque<LogEntry> history = new ArrayDeque<>();
    private final List<Consumer<LogEntry>> listeners = new CopyOnWriteArrayList<>();
    private final Object lock = new Object();

    /**
     * @param logDir          carpeta donde se guardan los registros (se crea si no existe)
     * @param maxFileBytes    tamano maximo de un archivo antes de rotar (mayor que 0)
     * @param maxRotatedFiles cuantos archivos viejos se conservan (1 o mas)
     * @param historySize     cuantos registros se guardan en memoria (1 o mas)
     * @throws IOException si no se puede crear la carpeta
     */
    public LoggingManager(Path logDir, long maxFileBytes, int maxRotatedFiles, int historySize)
            throws IOException {
        this.logDir = Objects.requireNonNull(logDir, "logDir").toAbsolutePath();
        if (maxFileBytes <= 0 || maxRotatedFiles < 1 || historySize < 1) {
            throw new IllegalArgumentException("Los limites del registro deben ser positivos");
        }
        this.maxFileBytes = maxFileBytes;
        this.maxRotatedFiles = maxRotatedFiles;
        this.historySize = historySize;
        Files.createDirectories(this.logDir);
    }

    /** Registra un mensaje informativo. */
    public void info(String source, String message) {
        log(LogLevel.INFO, source, message, null);
    }

    /** Registra una advertencia. */
    public void warn(String source, String message) {
        log(LogLevel.WARNING, source, message, null);
    }

    /** Registra un error. */
    public void error(String source, String message) {
        log(LogLevel.ERROR, source, message, null);
    }

    /** Registra un error junto con la excepcion que lo causo. */
    public void error(String source, String message, Throwable cause) {
        log(LogLevel.ERROR, source, message, cause);
    }

    /**
     * Registra un mensaje.
     *
     * @param level   nivel
     * @param source  componente que lo genera
     * @param message mensaje
     * @param cause   excepcion asociada (puede ser {@code null})
     */
    public void log(LogLevel level, String source, String message, Throwable cause) {
        Objects.requireNonNull(level, "level");
        String text = oneLine(message);
        if (cause != null) {
            text += " | " + oneLine(describe(cause));
        }
        LogEntry entry = new LogEntry(Instant.now(), level, oneLine(source), text);

        synchronized (lock) {
            history.addLast(entry);
            while (history.size() > historySize) {
                history.removeFirst();
            }
            writeToFile(entry);
        }

        for (Consumer<LogEntry> listener : listeners) {
            try {
                listener.accept(entry);
            } catch (RuntimeException error) {
                System.err.println("[LoggingManager] Un oyente del registro fallo: " + error);
            }
        }
    }

    /** @return copia del historial en memoria, del mas viejo al mas nuevo */
    public List<LogEntry> getHistory() {
        synchronized (lock) {
            return new ArrayList<>(history);
        }
    }

    /**
     * Agrega un oyente que se avisa cada vez que hay un registro nuevo (lo usa el panel de registros).
     *
     * @param listener oyente
     */
    public void addListener(Consumer<LogEntry> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Quita un oyente agregado con {@link #addListener(Consumer)}.
     *
     * @param listener oyente
     */
    public void removeListener(Consumer<LogEntry> listener) {
        listeners.remove(listener);
    }

    /** @return la carpeta donde se guardan los registros */
    public Path getLogDir() {
        return logDir;
    }

    // ------------------------------------------------------------------ interno

    private Path currentFile() {
        return logDir.resolve(BASE_NAME + ".log");
    }

    private Path rotatedFile(int number) {
        return logDir.resolve(BASE_NAME + "." + number + ".log");
    }

    private void writeToFile(LogEntry entry) {
        byte[] data = (entry.format() + System.lineSeparator()).getBytes(StandardCharsets.UTF_8);
        try {
            rotateIfNeeded(data.length);
            Files.write(currentFile(), data, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException error) {
            System.err.println("[LoggingManager] No se pudo escribir el registro: " + error.getMessage());
        }
    }

    private void rotateIfNeeded(long incomingBytes) throws IOException {
        Path current = currentFile();
        if (!Files.exists(current)) {
            return;
        }
        long size = Files.size(current);
        if (size == 0 || size + incomingBytes <= maxFileBytes) {
            return;
        }
        // Se elimina el mas viejo, se corren los demas un lugar y el actual pasa a ser el numero 1.
        Files.deleteIfExists(rotatedFile(maxRotatedFiles));
        for (int i = maxRotatedFiles - 1; i >= 1; i--) {
            Path source = rotatedFile(i);
            if (Files.exists(source)) {
                Files.move(source, rotatedFile(i + 1), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        Files.move(current, rotatedFile(1), StandardCopyOption.REPLACE_EXISTING);
    }

    private static String describe(Throwable error) {
        String text = error.toString();
        if (error.getCause() != null) {
            text += " (causa: " + error.getCause() + ")";
        }
        return text;
    }

    private static String oneLine(String text) {
        return text == null ? "" : text.replaceAll("[\\r\\n]+", " ");
    }
}
