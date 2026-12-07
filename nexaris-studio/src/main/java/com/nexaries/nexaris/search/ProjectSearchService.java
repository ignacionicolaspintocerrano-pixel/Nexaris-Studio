package com.nexaries.nexaris.search;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

/** Búsqueda local de solo lectura, limitada para cuidar memoria y rendimiento. */
public final class ProjectSearchService {
    private static final Set<String> IGNORED_DIRECTORIES = Set.of(
            ".git", ".idea", ".vscode", "target", "build", "out", "dist",
            "node_modules", "venv", ".venv", "__pycache__", ".gradle");
    private static final long MAX_FILE_BYTES = 1_000_000;
    private static final int MAX_FILES = 5_000;
    private static final int MAX_RESULTS = 1_000;

    public List<SearchResult> search(Path project, String query, boolean matchCase) throws IOException {
        if (project == null || !Files.isDirectory(project, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("La carpeta del proyecto no existe o no es válida.");
        if (query == null || query.isBlank()) throw new IllegalArgumentException("Escribí un texto para buscar.");
        Path root = project.toRealPath();
        List<SearchResult> results = new ArrayList<>();
        int[] inspected = {0};
        walk(root, root, query, matchCase, inspected, results);
        return List.copyOf(results);
    }

    private void walk(Path root, Path directory, String query, boolean matchCase,
                      int[] inspected, List<SearchResult> results) throws IOException {
        if (inspected[0] >= MAX_FILES || results.size() >= MAX_RESULTS) return;
        try (Stream<Path> entries = Files.list(directory)) {
            for (Path entry : entries.sorted().toList()) {
                if (inspected[0] >= MAX_FILES || results.size() >= MAX_RESULTS) break;
                if (Files.isSymbolicLink(entry)) continue;
                if (Files.isDirectory(entry, LinkOption.NOFOLLOW_LINKS)) {
                    if (!IGNORED_DIRECTORIES.contains(entry.getFileName().toString().toLowerCase(Locale.ROOT)))
                        walk(root, entry, query, matchCase, inspected, results);
                    continue;
                }
                if (!Files.isRegularFile(entry, LinkOption.NOFOLLOW_LINKS)) continue;
                inspected[0]++;
                long size = Files.size(entry);
                if (size > MAX_FILE_BYTES) continue;
                scanFile(root, entry, query, matchCase, results);
            }
        }
    }

    private void scanFile(Path root, Path file, String query, boolean matchCase,
                          List<SearchResult> results) throws IOException {
        String needle = matchCase ? query : query.toLowerCase(Locale.ROOT);
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null && results.size() < MAX_RESULTS) {
                number++;
                String candidate = matchCase ? line : line.toLowerCase(Locale.ROOT);
                if (candidate.contains(needle)) {
                    String display = line.length() > 300 ? line.substring(0, 297) + "..." : line;
                    results.add(new SearchResult(root.relativize(file), number, display));
                }
            }
        } catch (java.nio.charset.CharacterCodingException ignored) {
            // Los archivos binarios o con otra codificación se omiten.
        }
    }
}
