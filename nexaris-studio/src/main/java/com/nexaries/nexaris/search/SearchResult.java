package com.nexaries.nexaris.search;

import java.nio.file.Path;

/** Una coincidencia de búsqueda dentro de un archivo del proyecto. */
public record SearchResult(Path file, int lineNumber, String lineText) {
    public SearchResult {
        if (file == null || lineNumber < 1 || lineText == null) {
            throw new IllegalArgumentException("Resultado de búsqueda no válido.");
        }
    }
}
