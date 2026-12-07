package com.nexaries.nexaris.comm;

import com.nexaries.nexaris.events.Event;
import com.nexaries.nexaris.events.EventManager;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Consumer;

/** Enrutador local de mensajes entre módulos; no abre sockets ni inicia procesos. */
public final class CommunicationManager {
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<Consumer<MessageEnvelope>>> handlers = new ConcurrentHashMap<>();
    private final EventManager events;
    private final LongAdder delivered = new LongAdder();
    private final LongAdder failed = new LongAdder();

    public CommunicationManager(EventManager events) {
        this.events = Objects.requireNonNull(events, "events");
    }

    public AutoCloseable subscribe(String moduleId, Consumer<MessageEnvelope> handler) {
        requireText(moduleId, "moduleId");
        Objects.requireNonNull(handler, "handler");
        CopyOnWriteArrayList<Consumer<MessageEnvelope>> list = handlers.computeIfAbsent(moduleId, k -> new CopyOnWriteArrayList<>());
        list.add(handler);
        return () -> {
            list.remove(handler);
            if (list.isEmpty()) handlers.remove(moduleId, list);
        };
    }

    /** Entrega a los suscriptores del destino. Los fallos individuales no bloquean a los demás. */
    public int send(MessageEnvelope message) throws CommunicationException {
        Objects.requireNonNull(message, "message");
        List<Consumer<MessageEnvelope>> recipients = handlers.get(message.target());
        if (recipients == null || recipients.isEmpty()) {
            throw new CommunicationException("No hay receptores registrados para: " + message.target());
        }
        int count = 0;
        for (Consumer<MessageEnvelope> recipient : recipients) {
            try {
                recipient.accept(message);
                delivered.increment();
                count++;
            } catch (RuntimeException ex) {
                failed.increment();
            }
        }
        events.publish(Event.of("communication.message.sent", "communication.manager", message));
        if (count == 0) throw new CommunicationException("Todos los receptores rechazaron el mensaje");
        return count;
    }

    public int getSubscriberCount(String moduleId) {
        List<Consumer<MessageEnvelope>> list = handlers.get(moduleId);
        return list == null ? 0 : list.size();
    }
    public long getDeliveredCount() { return delivered.sum(); }
    public long getFailedCount() { return failed.sum(); }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " no puede estar vacío");
    }
}
