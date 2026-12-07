package com.nexaries.nexaris.notifications;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.nexaries.nexaris.events.Event;
import com.nexaries.nexaris.events.EventManager;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Centro de notificaciones con historial acotado, filtros y persistencia JSON opcional. */
public final class NotificationCenter {
    public static final String EVENT_CREATED = "notification.created";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type STORED_LIST = new TypeToken<List<StoredNotification>>() { }.getType();
    private final EventManager events;
    private final int capacity;
    private final List<StudioNotification> history = new ArrayList<>();
    private final CopyOnWriteArrayList<Consumer<StudioNotification>> listeners = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<Runnable> changeListeners = new CopyOnWriteArrayList<>();
    private Path storageFile;
    private IOException persistenceError;

    public NotificationCenter(EventManager events) { this(events, 200); }
    public NotificationCenter(EventManager events, int capacity) {
        this.events = Objects.requireNonNull(events, "events");
        if (capacity < 1) throw new IllegalArgumentException("La capacidad debe ser positiva");
        this.capacity = capacity;
    }

    /** Activa el historial persistente y carga los avisos existentes, si los hay. */
    public synchronized void enablePersistence(Path file) throws IOException {
        Path target = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        if (Files.exists(target)) {
            try {
                List<StoredNotification> stored = GSON.fromJson(Files.readString(target, StandardCharsets.UTF_8), STORED_LIST);
                if (stored == null) throw new IllegalArgumentException("El historial está vacío");
                List<StudioNotification> loaded = new ArrayList<>();
                for (StoredNotification item : stored) {
                    if (item == null) continue;
                    loaded.add(new StudioNotification(item.id, item.title, item.message,
                            NotificationLevel.valueOf(item.level), Instant.parse(item.createdAt), item.read));
                }
                synchronized (history) {
                    history.clear();
                    history.addAll(loaded);
                    trimHistory();
                }
            } catch (RuntimeException invalid) {
                throw new IOException("El historial de notificaciones está dañado o no es válido: " + target, invalid);
            }
        }
        // El archivo se activa solo después de cargarlo correctamente: nunca se pisa un historial dañado.
        storageFile = target;
    }

    public StudioNotification publish(String title, String message, NotificationLevel level) {
        StudioNotification notification = new StudioNotification(null, title, message, level, null, false);
        synchronized (history) { history.add(notification); trimHistory(); }
        persistQuietly();
        events.publish(Event.of(EVENT_CREATED, "notification.center", notification));
        for (Consumer<StudioNotification> listener : listeners) {
            try { listener.accept(notification); } catch (RuntimeException ignored) { }
        }
        notifyChanged();
        return notification;
    }

    public List<StudioNotification> history() {
        synchronized (history) { return List.copyOf(history); }
    }
    public List<StudioNotification> filter(String text, NotificationLevel level, Boolean unreadOnly) {
        return filter(text, level, unreadOnly, false);
    }
    /** Devuelve la más reciente de cada grupo título+nivel cuando groupRepeated es true. */
    public List<StudioNotification> filter(String text, NotificationLevel level, Boolean unreadOnly, boolean groupRepeated) {
        String query = text == null ? "" : text.trim().toLowerCase(java.util.Locale.ROOT);
        synchronized (history) {
            List<StudioNotification> result = new ArrayList<>();
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (int i = history.size() - 1; i >= 0; i--) {
                StudioNotification n = history.get(i);
                if (level != null && n.level() != level) continue;
                if (Boolean.TRUE.equals(unreadOnly) && n.read()) continue;
                if (!query.isEmpty() && !n.title().toLowerCase(java.util.Locale.ROOT).contains(query)
                        && !n.message().toLowerCase(java.util.Locale.ROOT).contains(query)) continue;
                String groupKey = n.level().name() + "\u0000" + n.title().toLowerCase(java.util.Locale.ROOT);
                if (groupRepeated && !seen.add(groupKey)) continue;
                result.add(n);
            }
            return List.copyOf(result);
        }
    }
    public long groupCount(StudioNotification notification) {
        Objects.requireNonNull(notification, "notification");
        synchronized (history) {
            return history.stream().filter(n -> n.level() == notification.level()
                    && n.title().equalsIgnoreCase(notification.title())).count();
        }
    }
    public long unreadCount() { synchronized (history) { return history.stream().filter(n -> !n.read()).count(); } }
    public boolean markRead(String id) {
        boolean changed = false;
        synchronized (history) {
            for (int i = 0; i < history.size(); i++) {
                StudioNotification item = history.get(i);
                if (item.id().equals(id)) { history.set(i, item.markRead()); changed = true; break; }
            }
        }
        if (changed) { persistQuietly(); notifyChanged(); }
        return changed;
    }
    public void markAllRead() {
        synchronized (history) {
            for (int i = 0; i < history.size(); i++) history.set(i, history.get(i).markRead());
        }
        persistQuietly();
        notifyChanged();
    }
    public void clear() { synchronized (history) { history.clear(); } persistQuietly(); notifyChanged(); }
    public Optional<String> persistenceError() {
        synchronized (this) { return persistenceError == null ? Optional.empty() : Optional.of(persistenceError.getMessage()); }
    }
    public AutoCloseable addListener(Consumer<StudioNotification> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
        return () -> listeners.remove(listener);
    }
    public AutoCloseable addChangeListener(Runnable listener) {
        changeListeners.add(Objects.requireNonNull(listener, "listener"));
        return () -> changeListeners.remove(listener);
    }
    private void notifyChanged() {
        for (Runnable listener : changeListeners) { try { listener.run(); } catch (RuntimeException ignored) { } }
    }

    private void trimHistory() {
        while (history.size() > capacity) history.remove(0);
    }
    private void persistQuietly() {
        Path target;
        List<StoredNotification> snapshot;
        synchronized (this) { target = storageFile; }
        if (target == null) return;
        synchronized (history) {
            snapshot = history.stream().map(n -> new StoredNotification(n.id(), n.title(), n.message(),
                    n.level().name(), n.createdAt().toString(), n.read())).toList();
        }
        try {
            if (target.getParent() != null) Files.createDirectories(target.getParent());
            Path temp = target.resolveSibling(target.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(snapshot), StandardCharsets.UTF_8);
            try { Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException unsupported) { Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING); }
            synchronized (this) { persistenceError = null; }
        } catch (IOException ex) {
            synchronized (this) { persistenceError = ex; }
        }
    }
    private record StoredNotification(String id, String title, String message, String level, String createdAt, boolean read) { }
}
