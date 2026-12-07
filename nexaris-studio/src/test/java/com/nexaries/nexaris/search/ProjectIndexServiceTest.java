package com.nexaries.nexaris.search;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProjectIndexServiceTest {
    @TempDir Path temp;

    @Test void buildsIndexAndFindsLine() throws Exception {
        Files.writeString(temp.resolve("Main.java"), "class Main {\n  // TODO revisar\n}\n");
        ProjectIndexService service = new ProjectIndexService();
        var index = service.build(temp);
        var hits = service.search(index, "TODO", false, 10);
        assertEquals(1, hits.size());
        assertEquals("Main.java", hits.get(0).relativePath());
        assertEquals(2, hits.get(0).line());
    }

    @Test void excludesBuildFolders() throws Exception {
        Files.createDirectories(temp.resolve("target"));
        Files.writeString(temp.resolve("target/Generated.java"), "secret marker");
        Files.writeString(temp.resolve("Source.java"), "public class Source {}\n");
        var index = new ProjectIndexService().build(temp);
        assertEquals(1, index.files().size());
        assertTrue(new ProjectIndexService().search(index, "secret", false, 10).isEmpty());
    }

    @Test void emptyQueryReturnsNoResults() throws Exception {
        Files.writeString(temp.resolve("A.txt"), "text");
        var index = new ProjectIndexService().build(temp);
        assertTrue(new ProjectIndexService().search(index, "  ", false, 10).isEmpty());
    }
}
