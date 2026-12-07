package com.nexaries.nexaris.workspace;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/** Administra y persiste el layout del espacio de trabajo en un archivo JSON elegido por el host. */
public final class WorkspaceManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path storageFile;
    private WorkspaceLayout current;

    public WorkspaceManager(Path storageFile) {
        this.storageFile = Objects.requireNonNull(storageFile, "storageFile").toAbsolutePath().normalize();
        current = new WorkspaceLayout();
    }
    public synchronized WorkspaceLayout current() { return current; }
    public synchronized void setCurrent(WorkspaceLayout layout) { current = Objects.requireNonNull(layout, "layout"); }
    public synchronized void save() throws IOException {
        Path parent = storageFile.getParent();
        if (parent != null) Files.createDirectories(parent);
        Path temp = storageFile.resolveSibling(storageFile.getFileName() + ".tmp");
        Files.writeString(temp, GSON.toJson(current), StandardCharsets.UTF_8);
        try { Files.move(temp, storageFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (IOException unsupportedAtomicMove) { Files.move(temp, storageFile, StandardCopyOption.REPLACE_EXISTING); }
    }
    public synchronized WorkspaceLayout load() throws IOException {
        if (!Files.exists(storageFile)) return current;
        WorkspaceLayout loaded;
        try {
            loaded = GSON.fromJson(Files.readString(storageFile, StandardCharsets.UTF_8), WorkspaceLayout.class);
            if (loaded == null || loaded.getName() == null || loaded.getName().isBlank())
                throw new IllegalArgumentException("Falta el nombre del espacio");
            if (loaded.getPanelVisibility() == null || loaded.getPanelPositions() == null)
                throw new IllegalArgumentException("El mapa de paneles no es válido");
            if (loaded.getDividerLocation() < 0) throw new IllegalArgumentException("Divisor inválido");
        } catch (RuntimeException ex) {
            throw new IOException("El archivo de espacio de trabajo está dañado o no es válido: " + storageFile, ex);
        }
        current = loaded;
        return current;
    }
    public Path getStorageFile() { return storageFile; }
}
