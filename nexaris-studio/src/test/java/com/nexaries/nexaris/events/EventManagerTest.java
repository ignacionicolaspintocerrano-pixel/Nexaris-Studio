package com.nexaries.nexaris.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** Pruebas del sistema central de eventos. */
class EventManagerTest {

    @Test
    void entregaElEventoAlSuscriptor() {
        EventManager manager = new EventManager();
        List<Event> received = new ArrayList<>();
        manager.subscribe("modulo.cargado", received::add);

        int delivered = manager.publish(Event.of("modulo.cargado", "prueba", "datos"));

        assertEquals(1, delivered);
        assertEquals(1, received.size());
        assertEquals("datos", received.get(0).payload());
        assertEquals("prueba", received.get(0).source());
    }

    @Test
    void soloRecibeLosEventosDeSuTipo() {
        EventManager manager = new EventManager();
        List<Event> received = new ArrayList<>();
        manager.subscribe("a", received::add);

        manager.publish(Event.of("b", "prueba", null));

        assertEquals(0, received.size());
    }

    @Test
    void suscriptorGeneralRecibeTodosLosEventos() {
        EventManager manager = new EventManager();
        List<Event> received = new ArrayList<>();
        manager.subscribe(EventManager.ALL_EVENTS, received::add);

        manager.publish(Event.of("a", "prueba", null));
        manager.publish(Event.of("b", "prueba", null));

        assertEquals(2, received.size());
    }

    @Test
    void cancelarLaSuscripcionDetieneLaEntrega() {
        EventManager manager = new EventManager();
        List<Event> received = new ArrayList<>();
        Subscription subscription = manager.subscribe("a", received::add);
        assertEquals(1, manager.getSubscriberCount("a"));

        subscription.cancel();
        int delivered = manager.publish(Event.of("a", "prueba", null));

        assertEquals(0, delivered);
        assertEquals(0, received.size());
        assertEquals(0, manager.getSubscriberCount("a"));
    }

    @Test
    void publicarSinSuscriptoresNoFalla() {
        EventManager manager = new EventManager();
        assertEquals(0, manager.publish(Event.of("nadie.escucha", "prueba", null)));
    }

    @Test
    void unSuscriptorQueFallaNoImpideQueLosDemasReciban() {
        List<Exception> errors = new ArrayList<>();
        EventManager manager = new EventManager((event, error) -> errors.add(error));
        AtomicInteger received = new AtomicInteger();
        manager.subscribe("x", e -> {
            throw new IllegalStateException("fallo a proposito");
        });
        manager.subscribe("x", e -> received.incrementAndGet());

        int delivered = manager.publish(Event.of("x", "prueba", null));

        assertEquals(1, delivered);
        assertEquals(1, received.get());
        assertEquals(1, errors.size());
        assertTrue(errors.get(0) instanceof IllegalStateException);
        assertEquals(1, manager.getFailedDeliveries());
    }

    @Test
    void siElManejadorDeErroresFallaLaEntregaContinua() {
        EventManager manager = new EventManager((event, error) -> {
            throw new RuntimeException("el manejador tambien falla");
        });
        AtomicInteger received = new AtomicInteger();
        manager.subscribe("x", e -> {
            throw new IllegalStateException("fallo");
        });
        manager.subscribe("x", e -> received.incrementAndGet());

        manager.publish(Event.of("x", "prueba", null));

        assertEquals(1, received.get());
    }

    @Test
    void rechazaDatosInvalidos() {
        EventManager manager = new EventManager();
        assertThrows(IllegalArgumentException.class, () -> manager.subscribe("  ", e -> { }));
        assertThrows(NullPointerException.class, () -> manager.subscribe("a", null));
        assertThrows(NullPointerException.class, () -> manager.publish(null));
        assertThrows(IllegalArgumentException.class, () -> Event.of("", "prueba", null));
        assertThrows(IllegalArgumentException.class,
                () -> manager.publish(Event.of(EventManager.ALL_EVENTS, "prueba", null)));
    }

    @Test
    void funcionaCorrectamenteConVariosHilos() throws Exception {
        EventManager manager = new EventManager();
        List<Event> received = new CopyOnWriteArrayList<>();
        manager.subscribe("x", received::add);

        int threads = 4;
        int perThread = 2_000;
        CountDownLatch done = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            new Thread(() -> {
                for (int i = 0; i < perThread; i++) {
                    manager.publish(Event.of("x", "hilo", i));
                }
                done.countDown();
            }).start();
        }
        done.await();

        assertEquals(threads * perThread, received.size());
    }

    @Test
    void rendimientoBasico() {
        EventManager manager = new EventManager();
        AtomicInteger counter = new AtomicInteger();
        manager.subscribe("x", e -> counter.incrementAndGet());
        manager.subscribe("x", e -> counter.incrementAndGet());
        manager.subscribe(EventManager.ALL_EVENTS, e -> counter.incrementAndGet());

        int events = 50_000;
        long start = System.nanoTime();
        for (int i = 0; i < events; i++) {
            manager.publish(Event.of("x", "rendimiento", i));
        }
        long millis = (System.nanoTime() - start) / 1_000_000;

        assertEquals(events * 3, counter.get());
        assertTrue(millis < 5_000, "50.000 eventos tardaron " + millis + " ms (limite 5000 ms)");
    }
}
