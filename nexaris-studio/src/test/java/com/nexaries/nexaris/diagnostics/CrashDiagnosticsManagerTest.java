package com.nexaries.nexaris.diagnostics;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class CrashDiagnosticsManagerTest {
    @TempDir Path temp;

    @Test void systemReportContainsUsefulRuntimeDetailsWithoutPersonalEnvironment() {
        String report = new CrashDiagnosticsManager().createSystemReport();
        assertTrue(report.contains("Nexaris Studio"));
        assertTrue(report.contains("Java:"));
        assertTrue(report.contains("Arquitectura:"));
        assertFalse(report.contains(System.getProperty("user.name")));
    }

    @Test void crashReportIncludesExceptionTypeAndRedactsCredentialAssignments() {
        var manager = new CrashDiagnosticsManager();
        String report = manager.createCrashReport(new IllegalStateException("token=abc123 password=hunter2"));
        assertTrue(report.contains("IllegalStateException"));
        assertTrue(report.contains("[REDACTADO]"));
        assertFalse(report.contains("abc123"));
        assertFalse(report.contains("hunter2"));
    }

    @Test void crashReportRedactsQuotedAndJsonStyleSecrets() {
        var manager = new CrashDiagnosticsManager();
        String report = manager.createCrashReport(new IllegalStateException(
                "password=\"two words\" token: \"json-secret\" api_key='quoted-value'"));
        assertFalse(report.contains("two words"));
        assertFalse(report.contains("json-secret"));
        assertFalse(report.contains("quoted-value"));
        assertTrue(report.contains("[REDACTADO]"));
    }

    @Test void uncaughtCrashIsKeptInMemoryUntilAReportIsRequested() {
        var manager = new CrashDiagnosticsManager();
        CrashDiagnosticsManager.recordUncaughtException(Thread.currentThread(),
                new IllegalArgumentException("token=private-value"));
        assertTrue(CrashDiagnosticsManager.hasCapturedCrash());
        String report = manager.createCurrentReport();
        assertTrue(report.contains("IllegalArgumentException"));
        assertTrue(report.contains("Hilo:"));
        assertFalse(report.contains("private-value"));
    }

    @Test void saveCreatesNewFileAndNeverOverwrites() throws Exception {
        var manager = new CrashDiagnosticsManager();
        Path destination = temp.resolve("diagnostico.txt");
        manager.saveReport(destination, "informe");
        assertEquals("informe", Files.readString(destination));
        assertThrows(java.io.IOException.class, () -> manager.saveReport(destination, "otro"));
        assertEquals("informe", Files.readString(destination));
    }

    @Test void saveRequiresTxtExtensionAndExistingParent() {
        var manager = new CrashDiagnosticsManager();
        assertThrows(IllegalArgumentException.class,
                () -> manager.saveReport(temp.resolve("informe.log"), "x"));
        assertThrows(java.io.IOException.class,
                () -> manager.saveReport(temp.resolve("missing").resolve("informe.txt"), "x"));
    }
}
