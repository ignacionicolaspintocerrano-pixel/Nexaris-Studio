package com.nexaries.nexaris.events;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sistema central de eventos de Nexaris Studio.
 *
 * <p>Los componentes se suscriben a un tipo de evento y reciben los eventos que otros
 * publican. La entrega es sincrona (en el mismo hilo que publica) y segura entre hilos.
 * Si un suscriptor falla, el error se informa al {@link SubscriberErrorHandler} y los
 * demas suscriptores igual reciben el evento.</p>
 */
public final class EventManager {

    /** Tipo especial: el suscriptor recibe todos los eventos. */
    public static final String ALL_EVENTS = "*";

    private final Map<String, List<Subscription>> subscriptions = new ConcurrentHashMap<>();
    private final SubscriberErrorHandler errorHandler;
    private final AtomicLong failedDeliveries = new AtomicLong();

    /** Crea un EventManager que escribe los errores de suscriptores en la consola de errores. */
    public EventManager() {
        this((event, error) -> System.err.println("[EventManager] Un suscriptor fallo con el evento '"
                + event.type() + "': " + error));
    }

    /**
     * Crea un EventManager con un manejador de errores propio.
     *
     * @param errorHandler recibe los errores de los suscriptores
     */
    public EventManager(SubscriberErrorHandler errorHandler) {
        this.errorHandler = Objects.requireNonNull(errorHandler, "errorHandler");
    }

    /**
     * Suscribe un receptor a un tipo de evento.
     *
     * @param eventType tipo de evento, o {@link #ALL_EVENTS} para recibir todos
     * @param listener  receptor
     * @return comprobante para cancelar la suscripcion
     */
    public Subscription subscribe(String eventType, EventListener listener) {
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(listener, "listener");
        if (eventType.isBlank()) {
            throw new IllegalArgumentException("El tipo de evento no puede estar vacio");
        }
        Subscription subscription = new Subscription(this, eventType, listener);
        subscriptions.computeIfAbsent(eventType, key -> new CopyOnWriteArrayList<>()).add(subscription);
        return subscription;
    }

    void unsubscribe(Subscription subscription) {
        List<Subscription> list = subscriptions.get(subscription.eventType());
        if (list != null) {
            list.remove(subscription);
        }
    }

    /**
     * Publica un evento y lo entrega a todos los suscriptores de su tipo y a los
     * suscriptores de {@link #ALL_EVENTS}.
     *
     * @param event el evento a publicar
     * @return cantidad de suscriptores que lo recibieron sin errores
     */
    public int publish(Event event) {
        Objects.requireNonNull(event, "event");
        if (ALL_EVENTS.equals(event.type())) {
            throw new IllegalArgumentException("No se puede publicar un evento de tipo '" + ALL_EVENTS + "'");
        }
        return deliver(subscriptions.get(event.type()), event)
                + deliver(subscriptions.get(ALL_EVENTS), event);
    }

    private int deliver(List<Subscription> list, Event event) {
        if (list == null) {
            return 0;
        }
        int delivered = 0;
        for (Subscription subscription : list) {
            try {
                subscription.listener().onEvent(event);
                delivered++;
            } catch (Exception error) {
                failedDeliveries.incrementAndGet();
                try {
                    errorHandler.handle(event, error);
                } catch (Exception ignored) {
                    // Un error dentro del manejador de errores no debe frenar la entrega.
                }
            }
        }
        return delivered;
    }

    /**
     * @param eventType tipo de evento
     * @return cantidad de suscriptores actuales de ese tipo
     */
    public int getSubscriberCount(String eventType) {
        List<Subscription> list = subscriptions.get(eventType);
        return list == null ? 0 : list.size();
    }

    /** @return cuantas entregas fallaron desde que se creo el EventManager */
    public long getFailedDeliveries() {
        return failedDeliveries.get();
    }
}
