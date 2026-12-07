package com.nexaries.nexaris.files;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class FileResourceServiceTest {
    @TempDir Path temp;
    private final FileResourceService service = new FileResourceService();

    @Test void listsProjectFilesRelativeToRoot() throws Exception {
        Files.createDirectories(temp.resolve("src/main"));
        Files.writeString(temp.resolve("README.md"), "hello");
        Files.writeString(temp.resolve("src/main/App.java"), "class App {}");
        var entries = service.scan(temp, false);
        assertEquals(2, entries.size());
        assertTrue(entries.stream().anyMatch(e -> e.path().toString().replace('\\', '/').equals("src/main/App.java")));
    }

    @Test void excludesHiddenAndGeneratedFoldersByDefault() throws Exception {
        Files.createDirectories(temp.resolve(".git"));
        Files.createDirectories(temp.resolve("target"));
        Files.writeString(temp.resolve(".env"), "secret");
        Files.writeString(temp.resolve(".git/config"), "x");
        Files.writeString(temp.resolve("target/build.txt"), "x");
        Files.writeString(temp.resolve("visible.txt"), "ok");
        var entries = service.scan(temp, false);
        assertEquals(1, entries.size());
        assertEquals("visible.txt", entries.get(0).name());
    }

    @Test void canIncludeHiddenFilesButStillSkipsGitAndTarget() throws Exception {
        Files.createDirectories(temp.resolve(".git"));
        Files.createDirectories(temp.resolve("target"));
        Files.writeString(temp.resolve(".env"), "secret");
        Files.writeString(temp.resolve(".git/config"), "x");
        Files.writeString(temp.resolve("target/build.txt"), "x");
        var entries = service.scan(temp, true);
        assertEquals(1, entries.size());
        assertEquals(".env", entries.get(0).name());
    }
}
