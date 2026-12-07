package com.nexaries.nexaris.diagnostics;

import com.nexaries.nexaris.launcher.ApplicationLauncher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.concurrent.atomic.AtomicReference;

/** Diagnóstico local: captura errores en memoria y exporta informes solo bajo demanda. */
public final class CrashDiagnosticsManager {
    private static final int MAX_STACK_CHARS = 24_000;
    private static final Pattern SECRET_ASSIGNMENT = Pattern.compile(
            "(?i)([\"']?(?:password|passwd|token|secret|api[_-]?key|authorization)[\"']?\\s*[=:]\\s*)(?:\"[^\"]*\"|'[^']*'|[^\\s,;]+)");
    private static final Pattern BEARER = Pattern.compile("(?i)Bearer\\s+[A-Za-z0-9._~+/-]+=*");
    private static final AtomicReference<CapturedCrash> LAST_CRASH = new AtomicReference<>();

    /** Conserva el último error no capturado solo en memoria; no escribe archivos ni transmite datos. */
    public static void recordUncaughtException(Thread thread, Throwable failure) {
        if (thread != null && failure != null) LAST_CRASH.set(new CapturedCrash(thread.getName(), failure, Instant.now()));
    }

    /** @return si se capturó un error no controlado durante esta sesión */
    public static boolean hasCapturedCrash() { return LAST_CRASH.get() != null; }

    /** Genera un informe con el último error no controlado, si existe. */
    public String createCurrentReport() {
        CapturedCrash captured = LAST_CRASH.get();
        if (captured == null) return createSystemReport();
        return createCrashReport(captured.failure()).replace(
                "--- Error capturado por el usuario ---", "--- Error no controlado capturado en memoria ---\nHilo: "
                        + sanitize(captured.threadName()) + "\nFecha: " + captured.time());
    }

    /** Crea un informe sin nombre de usuario, rutas personales ni variables de entorno. */
    public String createSystemReport() {
        StringBuilder out = new StringBuilder(512);
        out.append("Nexaris Studio — Informe de diagnóstico\n")
                .append("Generado: ").append(Instant.now()).append('\n')
                .append("Versión: ").append(ApplicationLauncher.VERSION).append('\n')
                .append("Java: ").append(safe(System.getProperty("java.version"))).append('\n')
                .append("VM: ").append(safe(System.getProperty("java.vm.name"))).append('\n')
                .append("Sistema: ").append(safe(System.getProperty("os.name"))).append('\n')
                .append("Versión del sistema: ").append(safe(System.getProperty("os.version"))).append('\n')
                .append("Arquitectura: ").append(safe(System.getProperty("os.arch"))).append('\n')
                .append("Procesadores disponibles: ").append(Runtime.getRuntime().availableProcessors()).append('\n')
                .append("Memoria JVM máxima (MB): ").append(Runtime.getRuntime().maxMemory() / (1024 * 1024)).append('\n')
                .append("Memoria JVM usada (MB): ").append((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024)).append('\n')
                .append("\nPrivacidad: no se incluyen nombre de usuario, rutas personales, variables de entorno ni archivos del proyecto.\n")
                .append("El informe permanece local; Nexaris Studio no lo envía automáticamente.\n");
        return out.toString();
    }

    /** Agrega la traza de una excepción, con límites y saneamiento básico. */
    public String createCrashReport(Throwable failure) {
        Objects.requireNonNull(failure, "failure");
        StringBuilder out = new StringBuilder(createSystemReport());
        out.append("\n--- Error capturado por el usuario ---\n")
                .append("Tipo: ").append(sanitize(failure.getClass().getName())).append('\n')
                .append("Mensaje: ").append(sanitize(String.valueOf(failure.getMessage()))).append('\n')
                .append("Traza:\n");
        StringBuilder trace = new StringBuilder();
        for (StackTraceElement element : failure.getStackTrace()) {
            if (trace.length() >= MAX_STACK_CHARS) break;
            trace.append("  at ").append(element.getClassName()).append('.')
                    .append(element.getMethodName()).append('(')
                    .append(element.getFileName() == null ? "Unknown Source" : element.getFileName())
                    .append(':').append(element.getLineNumber()).append(")\n");
        }
        out.append(sanitize(trace.toString()));
        if (failure.getCause() != null && failure.getCause() != failure) {
            out.append("\nCausa: ").append(sanitize(failure.getCause().getClass().getName()))
                    .append(" — ").append(sanitize(String.valueOf(failure.getCause().getMessage()))).append('\n');
        }
        return out.toString();
    }

    /** Guarda en una ruta elegida por el usuario y nunca sobrescribe archivos existentes. */
    public Path saveReport(Path destination, String report) throws IOException {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(report, "report");
        Path target = destination.toAbsolutePath().normalize();
        if (target.getFileName() == null || !target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".txt")) {
            throw new IllegalArgumentException("El informe debe guardarse con extensión .txt");
        }
        Path parent = target.getParent();
        if (parent == null || !Files.isDirectory(parent, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("La carpeta de destino no existe.");
        }
        Files.writeString(target, report, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        return target;
    }

    private record CapturedCrash(String threadName, Throwable failure, Instant time) { }

    private static String safe(String value) { return sanitize(value == null ? "No disponible" : value); }
    private static String sanitize(String value) {
        String cleaned = value == null ? "" : value.replaceAll("[\\r\\n\\p{Cntrl}&&[^\\n\\t]]", " ");
        String home = System.getProperty("user.home");
        if (home != null && !home.isBlank()) cleaned = cleaned.replace(home, "[RUTA_PERSONAL]");
        cleaned = SECRET_ASSIGNMENT.matcher(cleaned).replaceAll("$1[REDACTADO]");
        cleaned = BEARER.matcher(cleaned).replaceAll("Bearer [REDACTADO]");
        return cleaned.length() > MAX_STACK_CHARS ? cleaned.substring(0, MAX_STACK_CHARS) + "…" : cleaned;
    }
}
