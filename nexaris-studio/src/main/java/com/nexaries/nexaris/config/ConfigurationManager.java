package com.nexaries.nexaris.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Lee y guarda la configuracion de Nexaris Studio en un archivo JSON.
 *
 * <ul>
 *   <li>Si el archivo no existe, se crea con los valores predeterminados.</li>
 *   <li>Si un valor es invalido, se reemplaza por el predeterminado y se deja una advertencia
 *       en {@link #getWarnings()}.</li>
 *   <li>Si el archivo esta danado (JSON roto), se le cambia el nombre a
 *       {@code <archivo>.corrupt-<hora>} (no se borra) y se empieza con los valores predeterminados.</li>
 *   <li>El guardado es seguro: se escribe un archivo temporal y despues se reemplaza el original.</li>
 * </ul>
 *
 * <p>Los metodos devuelven copias: cambiar el objeto devuelto no modifica la configuracion real.
 * Para cambiarla se usa {@link #update(Consumer)}.</p>
 */
public final class ConfigurationManager {

    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final List<String> warnings = new ArrayList<>();
    private AppConfig current = new AppConfig();

    /**
     * @param file ruta del archivo JSON de configuracion
     */
    public ConfigurationManager(Path file) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath();
    }

    /**
     * Carga la configuracion desde el archivo (o la crea si no existe).
     *
     * @return copia de la configuracion cargada
     * @throws ConfigException si no se puede leer o escribir el archivo
     */
    public synchronized AppConfig load() throws ConfigException {
        warnings.clear();

        if (!Files.exists(file)) {
            current = new AppConfig();
            write(current);
            warnings.add("No habia archivo de configuracion; se creo uno con los valores predeterminados.");
            return current.copy();
        }

        String json;
        try {
            json = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new ConfigException("No se pudo leer la configuracion: " + file, error);
        }

        AppConfig loaded;
        try {
            loaded = gson.fromJson(json, AppConfig.class);
        } catch (JsonParseException error) {
            loaded = null;
        }

        if (loaded == null) {
            Path backup = backupCorruptFile();
            current = new AppConfig();
            write(current);
            warnings.add("El archivo de configuracion estaba danado; se guardo una copia como "
                    + backup.getFileName() + " y se uso la configuracion predeterminada.");
            return current.copy();
        }

        warnings.addAll(ConfigValidator.sanitize(loaded));
        current = loaded;
        return current.copy();
    }

    /** @return copia de la configuracion actual */
    public synchronized AppConfig getConfig() {
        return current.copy();
    }

    /**
     * Cambia la configuracion y la guarda. Si el resultado no es valido, no se cambia nada.
     *
     * <pre>{@code
     * manager.update(c -> c.language = "en");
     * }</pre>
     *
     * @param change accion que modifica la configuracion
     * @return copia de la configuracion nueva
     * @throws ConfigException si el cambio deja valores invalidos o no se puede guardar
     */
    public synchronized AppConfig update(Consumer<AppConfig> change) throws ConfigException {
        Objects.requireNonNull(change, "change");
        AppConfig candidate = current.copy();
        change.accept(candidate);
        List<String> problems = ConfigValidator.validate(candidate);
        if (!problems.isEmpty()) {
            throw new ConfigException("Configuracion invalida: " + String.join("; ", problems));
        }
        write(candidate);
        current = candidate;
        return current.copy();
    }

    /**
     * Vuelve a los valores predeterminados y los guarda.
     *
     * @return copia de la configuracion predeterminada
     * @throws ConfigException si no se puede guardar
     */
    public synchronized AppConfig resetToDefaults() throws ConfigException {
        AppConfig defaults = new AppConfig();
        write(defaults);
        current = defaults;
        return current.copy();
    }

    /** @return advertencias de la ultima carga (valores corregidos, archivo creado, etc.) */
    public synchronized List<String> getWarnings() {
        return new ArrayList<>(warnings);
    }

    /** @return ruta del archivo de configuracion */
    public Path getFile() {
        return file;
    }

    // ------------------------------------------------------------------ interno

    private void write(AppConfig config) throws ConfigException {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, gson.toJson(config), StandardCharsets.UTF_8);
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException notSupported) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException error) {
            throw new ConfigException("No se pudo guardar la configuracion: " + file, error);
        }
    }

    private Path backupCorruptFile() throws ConfigException {
        Path backup = file.resolveSibling(file.getFileName() + ".corrupt-" + System.currentTimeMillis());
        try {
            Files.move(file, backup);
        } catch (IOException error) {
            throw new ConfigException("No se pudo apartar el archivo danado: " + file, error);
        }
        return backup;
    }
}
