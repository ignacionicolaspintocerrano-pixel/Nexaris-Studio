package com.nexaries.nexaris.launcher;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

/** Prueba minima para comprobar que JUnit funciona en el proyecto. */
class ApplicationLauncherTest {

    @Test
    void nombreYVersionNoEstanVacios() {
        assertFalse(ApplicationLauncher.NAME.isBlank());
        assertFalse(ApplicationLauncher.VERSION.isBlank());
    }
}
