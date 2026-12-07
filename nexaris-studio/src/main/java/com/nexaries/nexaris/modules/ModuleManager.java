package com.nexaries.nexaris.modules;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Registro y ciclo de vida de los modulos integrados en Nexaris Studio.
 *
 * <p>Esta primera version administra instancias ya registradas por la aplicacion;
 * no descarga codigo externo ni instala extensiones dinamicamente.</p>
 */
public final class ModuleManager {
    private final Map<String, Entry> modules = new LinkedHashMap<>();

    /** Registra un modulo sin inicializarlo. */
    public synchronized void register(NexarisModule module) {
        Objects.requireNonNull(module, "module");
        String id = validateId(module.getId());
        String name = Objects.requireNonNull(module.getName(), "module.name").trim();
        if (name.isEmpty()) throw new IllegalArgumentException("El nombre del modulo no puede estar vacio");
        List<String> dependencies = module.getDependencies() == null
                ? List.of() : List.copyOf(module.getDependencies());
        for (String dependency : dependencies) {
            validateId(dependency);
            if (id.equals(dependency)) throw new IllegalArgumentException("Un modulo no puede depender de si mismo: " + id);
        }
        if (modules.containsKey(id)) throw new IllegalArgumentException("Ya existe un modulo con ID: " + id);
        modules.put(id, new Entry(module, name, dependencies));
    }

    /** Carga el modulo y, antes, sus dependencias registradas. */
    public synchronized void load(String id) throws ModuleException {
        loadInternal(validateId(id), new LinkedHashSet<>());
    }

    private void loadInternal(String id, Set<String> path) throws ModuleException {
        Entry entry = requireEntry(id);
        if (entry.state == ModuleState.DISABLED) throw new ModuleException("El modulo esta deshabilitado: " + id);
        if (entry.state == ModuleState.LOADED) return;
        if (!path.add(id)) throw new ModuleException("Se detecto una dependencia circular: " + String.join(" -> ", path) + " -> " + id);
        try {
            for (String dependency : entry.dependencies) loadInternal(dependency, path);
            entry.module.onLoad();
            entry.state = ModuleState.LOADED;
            entry.error = null;
        } catch (IllegalArgumentException error) {
            entry.state = ModuleState.FAILED;
            entry.error = describe(error);
            throw error;
        } catch (ModuleException error) {
            entry.state = ModuleState.FAILED;
            entry.error = error.getMessage();
            throw error;
        } catch (Exception error) {
            entry.state = ModuleState.FAILED;
            entry.error = describe(error);
            throw new ModuleException("No se pudo cargar el modulo '" + id + "': " + entry.error, error);
        } finally {
            path.remove(id);
        }
    }

    /** Descarga un modulo; no permite dejar cargado un modulo que dependa de el. */
    public synchronized void unload(String id) throws ModuleException {
        id = validateId(id);
        Entry entry = requireEntry(id);
        if (entry.state != ModuleState.LOADED) return;
        List<String> dependents = loadedDependentsOf(id);
        if (!dependents.isEmpty()) {
            throw new ModuleException("No se puede descargar '" + id + "'; hay modulos cargados que dependen de el: " + dependents);
        }
        try {
            entry.module.onUnload();
            entry.state = ModuleState.AVAILABLE;
            entry.error = null;
        } catch (Exception error) {
            entry.state = ModuleState.FAILED;
            entry.error = describe(error);
            throw new ModuleException("No se pudo descargar el modulo '" + id + "': " + entry.error, error);
        }
    }

    /** Deshabilita un modulo, descargandolo primero si estaba cargado. */
    public synchronized void disable(String id) throws ModuleException {
        id = validateId(id);
        Entry entry = requireEntry(id);
        if (entry.state == ModuleState.LOADED) unload(id);
        entry.state = ModuleState.DISABLED;
        entry.error = null;
    }

    /** Vuelve a habilitar un modulo sin cargarlo automaticamente. */
    public synchronized void enable(String id) {
        Entry entry = requireEntry(validateId(id));
        if (entry.state == ModuleState.DISABLED || entry.state == ModuleState.FAILED) {
            entry.state = ModuleState.AVAILABLE;
            entry.error = null;
        }
    }

    /** Elimina del registro un modulo que no este cargado ni tenga dependientes registrados. */
    public synchronized void unregister(String id) throws ModuleException {
        id = validateId(id);
        Entry entry = requireEntry(id);
        if (entry.state == ModuleState.LOADED) throw new ModuleException("Descarga el modulo antes de quitarlo del registro: " + id);
        List<String> dependents = registeredDependentsOf(id);
        if (!dependents.isEmpty()) throw new ModuleException("No se puede quitar '" + id + "'; otros modulos dependen de el: " + dependents);
        modules.remove(id);
    }

    public synchronized ModuleInfo getInfo(String id) {
        Entry entry = requireEntry(validateId(id));
        return entry.toInfo(id);
    }

    public synchronized Collection<ModuleInfo> getModules() {
        List<ModuleInfo> result = new ArrayList<>();
        modules.forEach((id, entry) -> result.add(entry.toInfo(id)));
        return Collections.unmodifiableList(result);
    }

    public synchronized boolean isRegistered(String id) {
        return modules.containsKey(validateId(id));
    }

    private Entry requireEntry(String id) {
        Entry entry = modules.get(id);
        if (entry == null) throw new IllegalArgumentException("No existe un modulo registrado con ID: " + id);
        return entry;
    }

    private List<String> loadedDependentsOf(String id) {
        List<String> result = new ArrayList<>();
        modules.forEach((candidate, entry) -> {
            if (entry.state == ModuleState.LOADED && entry.dependencies.contains(id)) result.add(candidate);
        });
        return result;
    }

    private List<String> registeredDependentsOf(String id) {
        List<String> result = new ArrayList<>();
        modules.forEach((candidate, entry) -> {
            if (!candidate.equals(id) && entry.dependencies.contains(id)) result.add(candidate);
        });
        return result;
    }

    private static String validateId(String id) {
        Objects.requireNonNull(id, "id");
        String normalized = id.trim();
        if (normalized.isEmpty() || !normalized.matches("[a-zA-Z0-9][a-zA-Z0-9._-]*")) {
            throw new IllegalArgumentException("ID de modulo invalido: " + id);
        }
        return normalized;
    }

    private static String describe(Exception error) {
        String message = error.getMessage();
        return error.getClass().getSimpleName() + (message == null || message.isBlank() ? "" : ": " + message);
    }

    private static final class Entry {
        private final NexarisModule module;
        private final String name;
        private final List<String> dependencies;
        private ModuleState state = ModuleState.AVAILABLE;
        private String error;

        private Entry(NexarisModule module, String name, List<String> dependencies) {
            this.module = module;
            this.name = name;
            this.dependencies = dependencies;
        }

        private ModuleInfo toInfo(String id) {
            return new ModuleInfo(id, name, dependencies, state, error);
        }
    }
}
