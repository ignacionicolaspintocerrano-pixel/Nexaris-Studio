# Revisión global Nexaris Studio — módulos 1 a 47

Fecha: 2026-12-06  
Tipo: revisión estática de fuentes, integración de interfaz y documentación. No es una certificación de compilación.

## Cambios aplicados

1. **Módulo 47 — Crash & Diagnostics Manager:** captura el último error no controlado en memoria, genera diagnóstico básico del entorno, redacta patrones habituales de credenciales y permite exportar un TXT bajo demanda. No transmite datos ni guarda informes automáticamente.
2. **Project Manager:** el nombre de un proyecto nuevo ahora pasa por la misma validación segura que archivos y carpetas. Se rechazan `.`/`..`, separadores, caracteres de control y caracteres no válidos de Windows.
3. **Project Manager:** el explorador omite enlaces simbólicos para no navegar accidentalmente fuera de la carpeta del proyecto.
4. **Backup & Recovery Manager:** la verificación de ZIP ahora limita el inventario a 20.000 entradas y 256 MiB de contenido descomprimido para reducir riesgo de consumo excesivo de recursos.
5. **Terminal Manager:** la salida visible conserva como máximo 1.000.000 de caracteres para evitar crecimiento ilimitado del área de texto.
6. Se conectó el módulo 47 al menú **Herramientas** y se añadieron pruebas JUnit para informes, captura en memoria, redacción y exportación sin sobrescritura.
7. **Communication Manager / MessageCodec:** se dejó de serializar directamente el record `MessageEnvelope` con Gson. Ahora se serializa un DTO de transporte cuyo `createdAt` es texto ISO-8601, evitando la reflexión sobre los campos privados de `java.time.Instant` que provoca `InaccessibleObjectException` en Java moderno.
8. **Communication Manager / pruebas:** la prueba de ida y vuelta ahora comprueba identificador, fecha y payload; se añadió un caso para rechazar fechas inválidas.

## Cobertura revisada

Se revisaron las fuentes Java integradas, las clases de servicio y diálogos, el punto de entrada, los contratos principales y la matriz de los 47 módulos. Se contrastaron los límites reales de los módulos parciales para evitar describir como completas funciones que solo detectan archivos, muestran inventarios o mantienen datos en memoria.

La matriz `MATRIZ_DE_IMPLEMENTACION.md` es la referencia de alcance por módulo. En particular, Marketplace, Cloud & Sync, Collaboration y Remote Development todavía no implementan servicios externos; Accessibility, Localization y Help requieren integración global más profunda; los módulos de análisis e inventario siguen siendo de alcance inicial.

## Verificación no ejecutada

- No se ejecutó Maven.
- No se ejecutó `javac` ni compilación Java.
- No se ejecutó JUnit.
- No se modificó la computadora del usuario.

La integridad del archivo ZIP se verifica al preparar la entrega. La compilación y las pruebas funcionales quedan pendientes de autorización expresa.

## Incidencias de pruebas reportadas por el usuario

Se recibieron dos fallos concretos de JUnit:
- `PlatformModulesTest.accessibilityRestoresOriginalFontsAndContrastDefaults`: se revisó la captura/restauración de fuentes diferidas del Look & Feel.
- `AdditionalModuleAnalyzerTest.dependencyManagerFindsMavenManifest`: se estabilizó el texto de resultado para incluir la frase esperada `no se instalan paquetes.`.

Las correcciones se incorporaron por inspección del código. No se ejecutaron Maven ni JUnit en este entorno; por tanto, no se afirma que esas pruebas estén aprobadas hasta ejecutar `mvn clean verify` en un entorno con Java y Maven.

## Correcciones adicionales de pruebas (2026-12-06)
- `AccessibilityManager`: captura las fuentes recorriendo `UIDefaults.keys()` y resuelve explícitamente `Label.font`, para evitar omitir fuentes heredadas/diferidas del Look & Feel.
- `AdditionalModuleAnalyzer`: expone la frase estable `no se instalan paquetes.` en el análisis de dependencias para que el resultado sea consistente y comprobable.
- Estas correcciones se realizaron por inspección del código. Maven/JUnit no se ejecutaron en este entorno; la compilación y las pruebas deben confirmarse en el equipo del usuario.

## Revisión adicional y verificación aislada — 2026-12-06

Se amplió la revisión del módulo 47 y se corrigió un caso de privacidad: el saneamiento de informes ahora redacta asignaciones de secretos con valores entre comillas o en formato similar a JSON, incluidos valores con espacios. Se añadió una prueba JUnit específica para `password="..."`, `token: "..."` y `api_key='...'`.

También se actualizó el README, que todavía describía el paquete como si solo hubiera recibido cambios de instrucciones, y se alineó su estado con la matriz real de módulos.

Comprobaciones realizadas en un entorno temporal, sin tocar el equipo del usuario:

- 77 fuentes Java principales y 16 clases de prueba identificadas.
- 89 métodos anotados con `@Test` después de añadir la prueba de redacción.
- `javac` compiló sintácticamente todas las fuentes principales y de prueba usando stubs temporales para las APIs externas Gson, FlatLaf y JUnit. Esto detecta errores de sintaxis y tipos básicos, pero **no valida la compatibilidad binaria ni el comportamiento real de esas dependencias**.
- Comprobación aislada de `AccessibilityManager`: escala de fuente 12 → 18 y restauración 18 → 12, correcta en el Look & Feel Metal del entorno.
- Comprobación aislada de `AdditionalModuleAnalyzer`: detecta `pom.xml` y emite el texto estable esperado.
- Comprobación aislada de `CrashDiagnosticsManager`: redacta valores simples, entrecomillados y con espacios; impide sobrescribir informes existentes.
- Integración de módulo 47 confirmada en el menú Herramientas de `MainWindow`.

**Pendiente:** Maven no está instalado en este entorno y el ZIP no incluye un Maven Wrapper ni dependencias locales. Por eso no se pudo ejecutar `mvn clean verify`, la compilación real con Gson/FlatLaf ni JUnit real. No se declara `BUILD SUCCESS` ni se afirma que las 89 pruebas hayan pasado.


## Preparación de paquete 1.0.0 — 2026-12-06

Esta preparación no equivale a una certificación de producción. Cambios incluidos en el paquete:
- La versión Maven y la versión mostrada por el lanzador pasan a `1.0.0` (sin sufijo SNAPSHOT).
- `compilar.bat` deja de depender de una ruta personal de OneDrive. Busca Maven en PATH, `MAVEN_HOME` o una carpeta hermana.
- El menú **Herramientas > Módulos adicionales** agrupa las herramientas en Proyecto y código, Nube y colaboración, y Plataforma.
- Marketplace incorpora búsqueda interactiva sobre el catálogo local de ejemplo.
- Collaboration permite agregar notas a la sesión local en memoria.
- Remote Development permite validar perfiles SSH/SFTP desde la interfaz, sin abrir conexiones ni guardar credenciales.
- Los módulos Marketplace, Cloud & Sync, Collaboration y Remote Development siguen siendo parciales: no se agregaron servicios de red, instalación ni transferencia de archivos.

No se ejecutaron Maven, `javac` ni JUnit durante esta preparación. Antes de distribuir la aplicación como versión estable, ejecutar `compilar.bat` y resolver todos los fallos reportados.
