package com.nexaries.nexaris.files;

import java.nio.file.Path;
import java.time.Instant;

/** Metadata de un recurso del proyecto; no contiene operaciones de escritura. */
public record ProjectFileEntry(Path path, String name, String type, long sizeBytes, Instant modifiedAt, boolean directory) {
    @Override public String toString() { return name; }
}
