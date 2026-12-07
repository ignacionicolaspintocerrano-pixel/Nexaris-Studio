package com.nexaries.nexaris.search;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProjectSearchServiceTest {
    @TempDir Path temp;

    @Test void findsMatchesAndReportsRelativePathAndLine() throws Exception {
        Path source = temp.resolve("src");
        Files.createDirectories(source);
        Files.writeString(source.resolve("Demo.java"), "class Demo {\n  void start() {}\n}\n");
        var found = new ProjectSearchService().search(temp, "start", true);
        assertEquals(1, found.size());
        assertEquals(Path.of("src", "Demo.java"), found.get(0).file());
        assertEquals(2, found.get(0).lineNumber());
    }

    @Test void ignoresBuildFoldersAndCanIgnoreCase() throws Exception {
        Files.createDirectories(temp.resolve("target"));
        Files.writeString(temp.resolve("target/Generated.java"), "SECRET_TOKEN\n");
        Files.writeString(temp.resolve("Readme.md"), "secret_token\n");
        var found = new ProjectSearchService().search(temp, "SECRET_TOKEN", false);
        assertEquals(1, found.size());
        assertEquals(Path.of("Readme.md"), found.get(0).file());
    }

    @Test void rejectsBlankQuery() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProjectSearchService().search(temp, "  ", false));
    }
}
