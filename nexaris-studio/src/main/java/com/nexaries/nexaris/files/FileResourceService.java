package com.nexaries.nexaris.files;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Inventario local de archivos, limitado y de solo lectura. */
public final class FileResourceService {
    public static final int DEFAULT_MAX_ENTRIES = 5000;
    private static final Set<String> IGNORED = Set.of(".git", "target", ".idea", ".vscode", "node_modules");

    public List<ProjectFileEntry> scan(Path project, boolean includeHidden) throws IOException {
        return scan(project, includeHidden, DEFAULT_MAX_ENTRIES);
    }

    public List<ProjectFileEntry> scan(Path project, boolean includeHidden, int maxEntries) throws IOException {
        if (project == null || !Files.isDirectory(project)) throw new IOException("La carpeta del proyecto no existe.");
        if (maxEntries < 1) throw new IllegalArgumentException("maxEntries debe ser mayor que cero.");
        Path root = project.toRealPath();
        List<ProjectFileEntry> entries = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                if (!dir.equals(root)) {
                    String name = dir.getFileName().toString();
                    if (IGNORED.contains(name) || (!includeHidden && name.startsWith("."))) return FileVisitResult.SKIP_SUBTREE;
                }
                return entries.size() >= maxEntries ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String name = file.getFileName().toString();
                if ((includeHidden || !name.startsWith(".")) && attrs.isRegularFile()) {
                    entries.add(toEntry(root, file, attrs, false));
                }
                return entries.size() >= maxEntries ? FileVisitResult.TERMINATE : FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFileFailed(Path file, IOException error) { return FileVisitResult.CONTINUE; }
        });
        entries.sort(Comparator.comparing(ProjectFileEntry::name, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(entries);
    }

    private static ProjectFileEntry toEntry(Path root, Path path, BasicFileAttributes attrs, boolean directory) {
        String name = path.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String type = dot > 0 && dot < name.length() - 1 ? name.substring(dot + 1).toUpperCase(Locale.ROOT) : "Archivo";
        return new ProjectFileEntry(root.relativize(path), name, type, attrs.size(), attrs.lastModifiedTime().toInstant(), directory);
    }
}
