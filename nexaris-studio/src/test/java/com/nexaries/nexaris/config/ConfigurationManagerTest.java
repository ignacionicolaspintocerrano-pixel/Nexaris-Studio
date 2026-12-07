package com.nexaries.nexaris.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas del Configuration Manager. Usan una carpeta temporal que JUnit limpia sola. */
class ConfigurationManagerTest {

    @TempDir
    Path dir;

    @Test
    void creaElArchivoConValoresPredeterminadosSiNoExiste() throws Exception {
        Path file = dir.resolve("carpeta-nueva").resolve("config.json");
        ConfigurationManager manager = new ConfigurationManager(file);

        AppConfig config = manager.load();

        assertTrue(Files.exists(file));
        assertEquals("es", config.language);
        assertEquals(1280, config.windowWidth);
        assertTrue(config.showLogPanel);
        assertEquals(1, manager.getWarnings().size());
    }

    @Test
    void guardaYLeeLosCambios() throws Exception {
        Path file = dir.resolve("config.json");
        ConfigurationManager first = new ConfigurationManager(file);
        first.load();
        first.update(c -> {
            c.language = "en";
            c.windowWidth = 1000;
            c.showLogPanel = false;
        });

        ConfigurationManager second = new ConfigurationManager(file);
        AppConfig config = second.load();

        assertEquals("en", config.language);
        assertEquals(1000, config.windowWidth);
        assertEquals(false, config.showLogPanel);
        assertTrue(second.getWarnings().isEmpty());
    }

    @Test
    void unCampoFaltanteConservaSuValorPredeterminado() throws Exception {
        Path file = dir.resolve("config.json");
        Files.writeString(file, "{\"language\": \"en\"}");

        AppConfig config = new ConfigurationManager(file).load();

        assertEquals("en", config.language);
        assertEquals(1280, config.windowWidth);
        assertTrue(config.showLogPanel);
    }

    @Test
    void losValoresInvalidosSeReemplazanYAvisan() throws Exception {
        Path file = dir.resolve("config.json");
        Files.writeString(file,
                "{\"language\":\"xx\",\"windowWidth\":5,\"accentColor\":\"azul\",\"logMaxRotatedFiles\":0}");
        ConfigurationManager manager = new ConfigurationManager(file);

        AppConfig config = manager.load();

        assertEquals("es", config.language);
        assertEquals(1280, config.windowWidth);
        assertEquals("#2F80ED", config.accentColor);
        assertEquals(5, config.logMaxRotatedFiles);
        assertEquals(4, manager.getWarnings().size());
    }

    @Test
    void unJsonDanadoSeApartaYSeUsanLosValoresPredeterminados() throws Exception {
        Path file = dir.resolve("config.json");
        Files.writeString(file, "{esto no es json");
        ConfigurationManager manager = new ConfigurationManager(file);

        AppConfig config = manager.load();

        assertEquals("es", config.language);
        assertTrue(Files.exists(file)); // se creo uno nuevo y valido
        try (Stream<Path> files = Files.list(dir)) {
            assertEquals(1, files.filter(p -> p.getFileName().toString().startsWith("config.json.corrupt-"))
                    .count());
        }
        assertEquals(1, manager.getWarnings().size());
    }

    @Test
    void unArchivoVacioSeTrataComoDanado() throws Exception {
        Path file = dir.resolve("config.json");
        Files.writeString(file, "");

        AppConfig config = new ConfigurationManager(file).load();

        assertEquals("es", config.language);
    }

    @Test
    void unCambioInvalidoSeRechazaYNoModificaNada() throws Exception {
        ConfigurationManager manager = new ConfigurationManager(dir.resolve("config.json"));
        manager.load();

        assertThrows(ConfigException.class, () -> manager.update(c -> c.windowWidth = 10));

        assertEquals(1280, manager.getConfig().windowWidth);
        assertEquals(1280, new ConfigurationManager(dir.resolve("config.json")).load().windowWidth);
    }

    @Test
    void getConfigDevuelveUnaCopia() throws Exception {
        ConfigurationManager manager = new ConfigurationManager(dir.resolve("config.json"));
        manager.load();

        AppConfig copy = manager.getConfig();
        copy.language = "en";

        assertEquals("es", manager.getConfig().language);
    }

    @Test
    void resetToDefaultsVuelveALosValoresOriginales() throws Exception {
        ConfigurationManager manager = new ConfigurationManager(dir.resolve("config.json"));
        manager.load();
        manager.update(c -> c.language = "en");

        manager.resetToDefaults();

        assertEquals("es", manager.getConfig().language);
        assertEquals("es", new ConfigurationManager(dir.resolve("config.json")).load().language);
    }

    @Test
    void elValidadorDetectaProblemasSinModificar() {
        AppConfig config = new AppConfig();
        config.language = "fr";

        assertEquals(1, ConfigValidator.validate(config).size());
        assertEquals("fr", config.language);
        assertTrue(ConfigValidator.validate(new AppConfig()).isEmpty());
    }
}
