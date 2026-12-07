package com.nexaries.nexaris.platform;

import com.nexaries.nexaris.accessibility.AccessibilityManager;
import com.nexaries.nexaris.cloud.CloudSyncManager;
import com.nexaries.nexaris.collaboration.CollaborationManager;
import com.nexaries.nexaris.help.HelpCenter;
import com.nexaries.nexaris.extensions.ExtensionManager;
import com.nexaries.nexaris.i18n.LocalizationManager;
import com.nexaries.nexaris.marketplace.MarketplaceCatalog;
import com.nexaries.nexaris.remote.RemoteDevelopmentManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import static org.junit.jupiter.api.Assertions.*;

class PlatformModulesTest {
    @TempDir Path temp;


    @Test void extensionInspectorFindsManifestWithoutExtractingPackage() throws Exception {
        Path packageFile = temp.resolve("sample.nexplugin");
        try (var zip = new ZipOutputStream(Files.newOutputStream(packageFile))) {
            zip.putNextEntry(new ZipEntry("META-INF/nexaris-plugin.properties"));
            zip.write("id=sample\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        var found = new ExtensionManager().inspect(temp);
        assertEquals(1, found.size());
        assertTrue(found.get(0).hasManifest());
    }

    @Test void marketplaceSearchFiltersLocalCatalog() {
        var catalog = new MarketplaceCatalog();
        assertFalse(catalog.all().isEmpty());
        assertTrue(catalog.search("python").stream().anyMatch(x -> x.id().contains("python")));
        assertTrue(catalog.search("not-found").isEmpty());
    }

    @Test void cloudPreviewIncludesProjectFilesAndExcludesSecretsAndBuildFolders() throws Exception {
        Files.writeString(temp.resolve("README.md"), "hello");
        Files.writeString(temp.resolve(".env"), "SECRET=x");
        Files.createDirectories(temp.resolve("TARGET"));
        Files.writeString(temp.resolve("TARGET/out.bin"), "binary");
        Files.writeString(temp.resolve("id_ed25519"), "PRIVATE KEY");
        Files.writeString(temp.resolve("identity.pem"), "PRIVATE KEY");
        var plan = new CloudSyncManager().preview(temp);
        assertEquals(1, plan.items().size());
        assertEquals("README.md", plan.items().get(0).relativePath());
        assertEquals(4, plan.omitted());
    }

    @Test void collaborationBoardAcceptsLocalNotesAndRejectsBlankNotes() {
        var board = new CollaborationManager();
        assertEquals(CollaborationManager.Role.OWNER, board.participants().get(0).role());
        assertEquals("Revisar módulo", board.addLocalNote("Usuario", "Revisar módulo").text());
        assertEquals(1, board.notes().size());
        assertThrows(IllegalArgumentException.class, () -> board.addLocalNote("x", " "));
    }

    @Test void remoteProfilesValidateInputsWithoutCredentials() {
        var remote = new RemoteDevelopmentManager();
        assertEquals(22, remote.validateAndAdd("Servidor", "dev.example", 22, "dev", "ssh").port());
        assertThrows(IllegalArgumentException.class, () -> remote.validateAndAdd("Bad", "host", 70000, "user", "SSH"));
        assertThrows(IllegalArgumentException.class, () -> remote.validateAndAdd("Bad", "host\tname", 22, "user", "SSH"));
        assertEquals(1, remote.profiles().size());
    }

    @Test void localizationFallsBackAndSwitchesLanguages() {
        var localization = new LocalizationManager();
        assertEquals("Nexaris Studio está listo", localization.text("app.ready"));
        localization.setLocale(Locale.ENGLISH);
        assertEquals("Nexaris Studio is ready", localization.text("app.ready"));
        assertEquals("missing.key", localization.text("missing.key"));
    }

    @Test void accessibilityRejectsExtremeTextScale() {
        var accessibility = new AccessibilityManager();
        assertThrows(IllegalArgumentException.class, () -> accessibility.applyTextScale(2.5f));
        assertThrows(IllegalArgumentException.class, () -> accessibility.applyTextScale(Float.NaN));
    }

    @Test void accessibilityRestoresOriginalFontsAndContrastDefaults() {
        var accessibility = new AccessibilityManager();
        var originalFont = javax.swing.UIManager.getFont("Label.font");
        Object originalForeground = javax.swing.UIManager.get("Label.foreground");
        Object originalPanelBackground = javax.swing.UIManager.get("Panel.background");

        accessibility.applyTextScale(1.5f);
        assertEquals(originalFont.getSize2D() * 1.5f,
                javax.swing.UIManager.getFont("Label.font").getSize2D(), 0.2f);
        accessibility.applyTextScale(1.0f);
        assertEquals(originalFont, javax.swing.UIManager.getFont("Label.font"));

        accessibility.applyHighContrast(true);
        assertEquals(java.awt.Color.WHITE, javax.swing.UIManager.get("Label.foreground"));
        assertDoesNotThrow(() -> accessibility.applyHighContrast(false));
        assertEquals(originalForeground, javax.swing.UIManager.get("Label.foreground"));
        assertEquals(originalPanelBackground, javax.swing.UIManager.get("Panel.background"));
    }

    @Test void helpSearchFindsTopics() {
        var help = new HelpCenter();
        assertFalse(help.search("terminal").isEmpty());
        assertTrue(help.search("nothing-matches").isEmpty());
    }
}
