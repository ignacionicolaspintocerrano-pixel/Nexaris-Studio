package com.nexaries.nexaris.cloud;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

/** Previsualiza qué se sincronizaría. No contiene cliente de red ni escribe archivos. */
public final class CloudSyncManager {
    private static final Set<String> EXCLUDED_DIRECTORIES = Set.of(
            ".git", "target", "build", "out", "dist", "node_modules", ".venv", "venv", ".gradle"
    );
    public record SyncItem(String relativePath, long sizeBytes, String action) {}
    public record SyncPlan(Path root, List<SyncItem> items, int omitted) { public SyncPlan { items = List.copyOf(items); } }
    public SyncPlan preview(Path root) throws IOException {
        if (root == null || !Files.isDirectory(root)) throw new IOException("Proyecto no válido");
        List<SyncItem> items = new ArrayList<>(); int omitted = 0;
        try (var walk = Files.walk(root, 8)) {
            Iterator<Path> iterator = walk.filter(p -> !Files.isSymbolicLink(p))
                    .filter(Files::isRegularFile).iterator();
            while (iterator.hasNext()) {
                Path p = iterator.next();
                Path rel = root.relativize(p); boolean skip = false;
                for (Path part : rel) {
                    if (EXCLUDED_DIRECTORIES.contains(part.toString().toLowerCase(Locale.ROOT))) {
                        skip = true;
                        break;
                    }
                }
                String fileName = p.getFileName().toString().toLowerCase(Locale.ROOT);
                boolean sensitiveFile = fileName.startsWith(".env")
                        || fileName.equals("id_rsa") || fileName.equals("id_ed25519")
                        || fileName.endsWith(".pem") || fileName.endsWith(".key")
                        || fileName.equals("credentials.json") || fileName.startsWith("secrets.");
                if (skip || sensitiveFile) { omitted++; continue; }
                if (items.size() >= 2000) { omitted++; continue; }
                items.add(new SyncItem(rel.toString(), Files.size(p), "Pendiente de comparar con proveedor"));
            }
        }
        return new SyncPlan(root.toAbsolutePath().normalize(), items, omitted);
    }
}
