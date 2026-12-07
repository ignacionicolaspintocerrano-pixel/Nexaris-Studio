# Revisión correctiva — Módulos 39–46

## Hallazgos y correcciones

1. **Accessibility Manager:** la desactivación del alto contraste podía intentar insertar valores `null` en `UIDefaults`, lo que podía producir una excepción. Ahora restaura cada valor original y elimina las claves que originalmente no existían.
2. **Escala de texto:** las fuentes se escalan siempre desde una captura original, evitando que aplicar 1.2x y luego 1.5x acumule escalados.
3. **Exploración del proyecto:** `AdditionalModuleAnalyzer` podía incluir archivos simbólicos y consultar destinos fuera de la carpeta elegida. Ahora omite enlaces simbólicos.
4. **Cloud & Sync:** el inventario materializaba todos los archivos en memoria antes de aplicar el límite. Ahora recorre en streaming, conserva el límite de 2.000 elementos y excluye directorios generados ignorando mayúsculas/minúsculas. También omite `.env*`, claves privadas habituales, archivos `.pem`/`.key`, `credentials.json` y `secrets.*`.
5. **Remote Development:** la validación de host no rechazaba tabulaciones ni otros caracteres de control. Ahora rechaza espacios, controles y separadores peligrosos.
6. **Pruebas:** se ampliaron las pruebas JUnit para cubrir restauración de apariencia, escalado no acumulativo, hosts inválidos y exclusiones de secretos.

## Estado de revisión

- Inspección estática de las clases de los módulos 39–46 y su integración en el menú: realizada.
- Integridad del archivo ZIP: comprobada.
- Compilación Java/Maven y ejecución JUnit: no realizadas en esta revisión.
- Los módulos 40–43 siguen siendo bases locales sin servicios externos; 44–46 requieren integración más profunda en toda la interfaz. No se declaran terminados para producción.

## Archivos corregidos

- `src/main/java/com/nexaries/nexaris/accessibility/AccessibilityManager.java`
- `src/main/java/com/nexaries/nexaris/cloud/CloudSyncManager.java`
- `src/main/java/com/nexaries/nexaris/remote/RemoteDevelopmentManager.java`
- `src/main/java/com/nexaries/nexaris/ui/AdditionalModuleAnalyzer.java`
- `src/test/java/com/nexaries/nexaris/platform/PlatformModulesTest.java`
- `docs/ENTREGA_MODULOS_39_46.md`
- `docs/MATRIZ_DE_IMPLEMENTACION.md`
