package com.nexaries.nexaris.comm;

import com.google.gson.JsonObject;
import com.nexaries.nexaris.events.EventManager;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CommunicationManagerTest {
    @Test void routesMessageToTarget() throws Exception {
        CommunicationManager manager = new CommunicationManager(new EventManager());
        var received = new java.util.concurrent.atomic.AtomicReference<MessageEnvelope>();
        manager.subscribe("editor", received::set);
        MessageEnvelope message = MessageEnvelope.create("project", "editor", "document.open", new JsonObject());
        assertEquals(1, manager.send(message));
        assertEquals(message.messageId(), received.get().messageId());
        assertEquals(1, manager.getDeliveredCount());
    }
    @Test void codecRoundTripsMessage() {
        MessageCodec codec = new MessageCodec();
        MessageEnvelope original = MessageEnvelope.create("a", "b", "ping", new JsonObject());
        String json = codec.encode(original);
        MessageEnvelope decoded = codec.decode(json);

        assertTrue(json.contains(original.createdAt().toString()));
        assertEquals(original.messageId(), decoded.messageId());
        assertEquals(original.createdAt(), decoded.createdAt());
        assertEquals(original.payload(), decoded.payload());
    }
    @Test void rejectsInvalidTimestampInJson() {
        MessageCodec codec = new MessageCodec();
        String json = """
                {"schemaVersion":1,"messageId":"id-1","source":"a","target":"b",
                 "type":"ping","createdAt":"not-an-instant","payload":{}}
                """;
        assertThrows(IllegalArgumentException.class, () -> codec.decode(json));
    }

    @Test void rejectsUnknownDestination() {
        CommunicationManager manager = new CommunicationManager(new EventManager());
        assertThrows(CommunicationException.class, () -> manager.send(MessageEnvelope.create("a", "missing", "ping", null)));
    }
}
