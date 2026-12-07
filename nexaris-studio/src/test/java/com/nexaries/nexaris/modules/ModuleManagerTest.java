package com.nexaries.nexaris.modules;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class ModuleManagerTest {
    @Test void registraModulosSinCargarlos() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("editor", List.of());
        manager.register(module);
        assertEquals(ModuleState.AVAILABLE, manager.getInfo("editor").state());
        assertFalse(module.loaded);
    }

    @Test void cargaModuloYDependenciasPrimero() throws Exception {
        ModuleManager manager = new ModuleManager();
        TestModule core = new TestModule("core", List.of());
        TestModule editor = new TestModule("editor", List.of("core"));
        manager.register(core); manager.register(editor);
        manager.load("editor");
        assertTrue(core.loaded); assertTrue(editor.loaded);
        assertEquals(ModuleState.LOADED, manager.getInfo("core").state());
        assertEquals(ModuleState.LOADED, manager.getInfo("editor").state());
    }

    @Test void noPermiteDescargarDependenciaEnUso() throws Exception {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("core", List.of()));
        manager.register(new TestModule("editor", List.of("core")));
        manager.load("editor");
        assertThrows(ModuleException.class, () -> manager.unload("core"));
    }

    @Test void descargaEnOrdenCorrecto() throws Exception {
        ModuleManager manager = new ModuleManager();
        TestModule core = new TestModule("core", List.of());
        manager.register(core); manager.load("core"); manager.unload("core");
        assertFalse(core.loaded);
        assertEquals(ModuleState.AVAILABLE, manager.getInfo("core").state());
    }

    @Test void deshabilitaYVuelveAHabilitar() throws Exception {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("editor", List.of()));
        manager.disable("editor");
        assertEquals(ModuleState.DISABLED, manager.getInfo("editor").state());
        assertThrows(ModuleException.class, () -> manager.load("editor"));
        manager.enable("editor");
        assertEquals(ModuleState.AVAILABLE, manager.getInfo("editor").state());
    }

    @Test void rechazaIdsDuplicados() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("editor", List.of()));
        assertThrows(IllegalArgumentException.class, () -> manager.register(new TestModule("editor", List.of())));
    }

    @Test void detectaDependenciasNoRegistradas() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("editor", List.of("core")));
        assertThrows(IllegalArgumentException.class, () -> manager.load("editor"));
    }

    @Test void detectaDependenciasCirculares() throws Exception {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("a", List.of("b")));
        manager.register(new TestModule("b", List.of("a")));
        assertThrows(ModuleException.class, () -> manager.load("a"));
    }

    @Test void registraElFalloDeInicializacion() {
        ModuleManager manager = new ModuleManager();
        TestModule broken = new TestModule("broken", List.of());
        broken.failOnLoad = true; manager.register(broken);
        ModuleException error = assertThrows(ModuleException.class, () -> manager.load("broken"));
        assertTrue(error.getMessage().contains("broken"));
        assertEquals(ModuleState.FAILED, manager.getInfo("broken").state());
        assertNotNull(manager.getInfo("broken").error());
    }

    @Test void noPermiteQuitarModuloConDependientesRegistrados() throws Exception {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("core", List.of()));
        manager.register(new TestModule("editor", List.of("core")));
        assertThrows(ModuleException.class, () -> manager.unregister("core"));
    }

    private static final class TestModule implements NexarisModule {
        private final String id; private final List<String> dependencies;
        private boolean loaded; private boolean failOnLoad;
        private TestModule(String id, List<String> dependencies) { this.id=id; this.dependencies=dependencies; }
        public String getId() { return id; }
        public String getName() { return id; }
        public List<String> getDependencies() { return dependencies; }
        public void onLoad() throws Exception { if (failOnLoad) throw new Exception("fallo de prueba"); loaded=true; }
        public void onUnload() { loaded=false; }
    }
}
