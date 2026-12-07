package com.nexaries.nexaris.notifications;

import com.nexaries.nexaris.events.EventManager;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class NotificationCenterTest {
    @Test void publishesTracksAndMarksNotificationsRead() {
        EventManager events = new EventManager();
        AtomicInteger eventCount = new AtomicInteger();
        events.subscribe(NotificationCenter.EVENT_CREATED, event -> eventCount.incrementAndGet());
        NotificationCenter center = new NotificationCenter(events, 3);
        StudioNotification first = center.publish("Build", "Build completed", NotificationLevel.SUCCESS);
        assertEquals(1, center.unreadCount());
        assertTrue(center.markRead(first.id()));
        assertEquals(0, center.unreadCount());
        assertEquals(1, eventCount.get());
    }
    @Test void keepsHistoryWithinConfiguredCapacity() {
        NotificationCenter center = new NotificationCenter(new EventManager(), 2);
        center.publish("One", "First", NotificationLevel.INFO);
        center.publish("Two", "Second", NotificationLevel.WARNING);
        center.publish("Three", "Third", NotificationLevel.ERROR);
        assertEquals(2, center.history().size());
        assertEquals("Two", center.history().get(0).title());
    }
    @Test void filtersByTextLevelAndUnreadState() {
        NotificationCenter center = new NotificationCenter(new EventManager());
        center.publish("Build", "Compilation completed", NotificationLevel.SUCCESS);
        center.publish("Git", "Commit failed", NotificationLevel.ERROR);
        assertEquals(1, center.filter("compilation", null, true).size());
        assertEquals(1, center.filter("", NotificationLevel.ERROR, null).size());
        assertEquals(2, center.filter("", null, true).size());
    }

    @Test void groupsRepeatedNotificationsByTitleAndLevel() {
        NotificationCenter center = new NotificationCenter(new EventManager());
        center.publish("Build", "First build", NotificationLevel.SUCCESS);
        center.publish("Build", "Second build", NotificationLevel.SUCCESS);
        center.publish("Build", "Failed build", NotificationLevel.ERROR);
        assertEquals(2, center.filter("", null, null, true).size());
        StudioNotification latestSuccess = center.filter("", NotificationLevel.SUCCESS, null, true).get(0);
        assertEquals("Second build", latestSuccess.message());
        assertEquals(2, center.groupCount(latestSuccess));
    }

    @Test void persistsHistoryAndReadState() throws Exception {
        java.nio.file.Path file = java.nio.file.Files.createTempDirectory("nexaris-notifications").resolve("history.json");
        NotificationCenter first = new NotificationCenter(new EventManager());
        first.enablePersistence(file);
        StudioNotification item = first.publish("Build", "Completed", NotificationLevel.SUCCESS);
        first.markRead(item.id());
        NotificationCenter restored = new NotificationCenter(new EventManager());
        restored.enablePersistence(file);
        assertEquals(1, restored.history().size());
        assertEquals(0, restored.unreadCount());
        assertEquals("Build", restored.history().get(0).title());
    }

    @Test void notifiesListenersWithoutLettingOneFailureBlockOthers() throws Exception {
        NotificationCenter center = new NotificationCenter(new EventManager());
        AtomicInteger received = new AtomicInteger();
        center.addListener(item -> { throw new IllegalStateException("listener failure"); });
        center.addListener(item -> received.incrementAndGet());
        center.publish("Info", "Hello", NotificationLevel.INFO);
        assertEquals(1, received.get());
    }
}
