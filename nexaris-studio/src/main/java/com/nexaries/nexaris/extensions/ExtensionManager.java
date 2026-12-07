package com.nexaries.nexaris.extensions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipFile;

/** Inspección segura de paquetes: nunca extrae, carga ni ejecuta código. */
public final class ExtensionManager {
    public record ExtensionCandidate(Path file, String format, boolean hasManifest, String status) {}
    private static final Set<String> FORMATS = Set.of("jar", "zip", "vsix", "nexplugin");
    public List<ExtensionCandidate> inspect(Path root) throws IOException {
        if (root == null || !Files.isDirectory(root)) throw new IOException("Carpeta de extensiones no válida");
        List<ExtensionCandidate> result = new ArrayList<>();
        try (var paths = Files.walk(root, 5)) {
            for (Path p : paths.filter(Files::isRegularFile).filter(p -> !Files.isSymbolicLink(p)).limit(5000).toList()) {
                String n = p.getFileName().toString(); int dot = n.lastIndexOf('.');
                if (dot < 0) continue;
                String ext = n.substring(dot + 1).toLowerCase(Locale.ROOT);
                if (!FORMATS.contains(ext)) continue;
                boolean manifest = false;
                if (Files.size(p) <= 64L * 1024 * 1024 && (ext.equals("zip") || ext.equals("jar") || ext.equals("nexplugin") || ext.equals("vsix"))) {
                    try (ZipFile zip = new ZipFile(p.toFile())) {
                        manifest = zip.getEntry("META-INF/nexaris-plugin.properties") != null
                                || zip.getEntry("nexaris-plugin.properties") != null
                                || zip.getEntry("extension.json") != null;
                    } catch (IOException ignored) { }
                }
                result.add(new ExtensionCandidate(p, ext, manifest, manifest ? "Manifiesto detectado; requiere revisión" : "Sin manifiesto Nexaris reconocido"));
            }
        }
        result.sort(Comparator.comparing(c -> c.file().toString().toLowerCase(Locale.ROOT)));
        return List.copyOf(result);
    }
}
