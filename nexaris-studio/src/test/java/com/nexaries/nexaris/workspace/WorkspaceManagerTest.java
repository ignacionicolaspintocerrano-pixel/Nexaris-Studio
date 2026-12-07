package com.nexaries.nexaris.workspace;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class WorkspaceManagerTest {
    @TempDir Path temp;
    @Test void savesAndLoadsWorkspaceLayout() throws Exception {
        Path file = temp.resolve("workspace.json");
        WorkspaceManager manager = new WorkspaceManager(file);
        manager.current().setName("Java Workspace");
        manager.current().setDividerLocation(640);
        manager.current().setPanelVisible("terminal", true);
        manager.current().setPanelPosition("terminal", "BOTTOM");
        manager.save();
        WorkspaceManager restored = new WorkspaceManager(file);
        WorkspaceLayout layout = restored.load();
        assertEquals("Java Workspace", layout.getName());
        assertEquals(640, layout.getDividerLocation());
        assertTrue(layout.isPanelVisible("terminal", false));
        assertEquals("BOTTOM", layout.getPanelPositions().get("terminal"));
    }
    @Test void rejectsCorruptWorkspaceFileWithoutReplacingCurrentState() throws Exception {
        Path file = temp.resolve("broken.json");
        java.nio.file.Files.writeString(file, "{not-json");
        WorkspaceManager manager = new WorkspaceManager(file);
        manager.current().setName("Keep me");
        assertThrows(java.io.IOException.class, manager::load);
        assertEquals("Keep me", manager.current().getName());
    }

    @Test void rejectsBlankWorkspaceName() {
        WorkspaceLayout layout = new WorkspaceLayout();
        assertThrows(IllegalArgumentException.class, () -> layout.setName(" "));
    }
}
