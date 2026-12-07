package com.nexaries.nexaris.search;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileVisitResult;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Índice textual local, reconstruible y acotado. Nunca modifica el proyecto. */
public final class ProjectIndexService {
    private static final int MAX_FILES = 2_000;
    private static final long MAX_FILE_BYTES = 256_000L;
    private static final long MAX_INDEX_BYTES = 16_000_000L;
    private static final Set<String> EXCLUDED = Set.of(".git", ".idea", ".vscode", "target", "build", "out", "dist", "node_modules", ".venv", "venv", ".gradle");
    private static final Set<String> TEXT = Set.of("java", "py", "js", "ts", "jsx", "tsx", "php", "c", "h", "cpp", "hpp", "cs", "go", "rs", "md", "txt", "xml", "yml", "yaml", "json", "toml", "ini", "properties", "gradle", "kts", "sql", "html", "css", "scss", "sh", "bat", "ps1");

    public record IndexedFile(Path path, String relativePath, String content, long sizeBytes) { }
    public record SearchHit(String relativePath, int line, String preview) { }
    public record IndexSnapshot(Path root, List<IndexedFile> files, int skippedLargeOrBinary) {
        public IndexSnapshot { files = List.copyOf(files); }
    }

    public IndexSnapshot build(Path projectRoot) throws IOException {
        if (projectRoot == null || !Files.isDirectory(projectRoot)) throw new IOException("La carpeta del proyecto no existe o no es accesible.");
        Path root = projectRoot.toRealPath();
        List<Path> candidates = new ArrayList<>();
        Files.walkFileTree(root, java.util.Set.of(), 8, new SimpleFileVisitor<>() {
            @Override public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) {
                if (!dir.equals(root) && excluded(root.relativize(dir))) return FileVisitResult.SKIP_SUBTREE;
                return FileVisitResult.CONTINUE;
            }
            @Override public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() && !Files.isSymbolicLink(file) && TEXT.contains(extension(file))) {
                    candidates.add(file);
                    if (candidates.size() >= MAX_FILES) return FileVisitResult.TERMINATE;
                }
                return FileVisitResult.CONTINUE;
            }
        });
        candidates.sort(Comparator.comparing(p -> root.relativize(p).toString().toLowerCase(Locale.ROOT)));
        List<IndexedFile> indexed = new ArrayList<>();
        int skipped = 0;
        long totalBytes = 0;
        for (Path file : candidates) {
            long size = Files.size(file);
            if (size > MAX_FILE_BYTES || totalBytes + size > MAX_INDEX_BYTES) { skipped++; continue; }
            try {
                String content = Files.readString(file, StandardCharsets.UTF_8);
                if (content.indexOf('\u0000') >= 0) { skipped++; continue; }
                indexed.add(new IndexedFile(file, root.relativize(file).toString(), content, size));
                totalBytes += size;
            } catch (IOException | RuntimeException ex) { skipped++; }
        }
        return new IndexSnapshot(root, indexed, skipped);
    }

    public List<SearchHit> search(IndexSnapshot snapshot, String query, boolean matchCase, int maxHits) {
        if (snapshot == null) throw new IllegalArgumentException("El índice no puede ser null.");
        if (query == null || query.isBlank()) return List.of();
        if (maxHits < 1) throw new IllegalArgumentException("maxHits debe ser mayor que cero.");
        String needle = matchCase ? query : query.toLowerCase(Locale.ROOT);
        List<SearchHit> hits = new ArrayList<>();
        for (IndexedFile file : snapshot.files()) {
            String[] lines = file.content().split("\\R", -1);
            for (int i = 0; i < lines.length; i++) {
                String candidate = matchCase ? lines[i] : lines[i].toLowerCase(Locale.ROOT);
                int at = candidate.indexOf(needle);
                if (at >= 0) {
                    String preview = lines[i].strip();
                    if (preview.length() > 240) preview = preview.substring(0, 237) + "...";
                    hits.add(new SearchHit(file.relativePath(), i + 1, preview));
                    if (hits.size() >= maxHits) return List.copyOf(hits);
                }
            }
        }
        return List.copyOf(hits);
    }

    private static boolean excluded(Path relative) {
        for (Path part : relative) if (EXCLUDED.contains(part.toString().toLowerCase(Locale.ROOT))) return true;
        return false;
    }
    private static String extension(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1);
    }
}
