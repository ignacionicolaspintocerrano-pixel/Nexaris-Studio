package com.nexaries.nexaris.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class AdditionalModuleAnalyzerTest {
    @TempDir Path temp;

    @Test void taskflowFindsMarkersWithLineNumbers() throws Exception {
        Path source=temp.resolve("Example.java");
        Files.writeString(source,"class Example {\n // TODO: finish this\n // FIXME fix later\n}\n");
        String result=AdditionalModuleAnalyzer.analyze(temp, AdditionalModulesDialog.Module.TASKFLOW);
        assertTrue(result.contains("Example.java:2 [TODO]"));
        assertTrue(result.contains("Example.java:3 [FIXME]"));
    }

    @Test void dependencyManagerFindsMavenManifest() throws Exception {
        Files.writeString(temp.resolve("pom.xml"),"<project/>");
        String result=AdditionalModuleAnalyzer.analyze(temp, AdditionalModulesDialog.Module.DEPENDENCY);
        assertTrue(result.contains("pom.xml"));
        assertTrue(result.contains("no se instalan paquetes"));
    }

    @Test void profileManagerDoesNotExposeEnvironmentValues() throws Exception {
        Files.writeString(temp.resolve(".env.example"),"TOKEN=do-not-print\n");
        String result=AdditionalModuleAnalyzer.analyze(temp, AdditionalModulesDialog.Module.PROFILES);
        assertTrue(result.contains(".env.example"));
        assertFalse(result.contains("do-not-print"));
    }

    @Test void projectBuilderDetectsProjectKinds() throws Exception {
        Files.writeString(temp.resolve("pom.xml"),"<project/>");
        Files.writeString(temp.resolve("package.json"),"{}");
        String result=AdditionalModuleAnalyzer.analyze(temp, AdditionalModulesDialog.Module.PROJECT_BUILDER);
        assertTrue(result.contains("Java / Maven"));
        assertTrue(result.contains("Node.js"));
    }

    @Test void reportContainsInventoryAndReadOnlyNotice() throws Exception {
        Files.writeString(temp.resolve("notes.md"),"hello");
        String result=AdditionalModuleAnalyzer.analyze(temp, AdditionalModulesDialog.Module.REPORT);
        assertTrue(result.contains("notes.md"));
        assertTrue(result.contains("solo lectura"));
    }
}
