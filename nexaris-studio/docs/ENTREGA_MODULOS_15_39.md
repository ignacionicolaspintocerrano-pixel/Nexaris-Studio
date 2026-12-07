# Nexaris Studio — actualización funcional de módulos 15–39

Esta entrega amplía los analizadores locales de los módulos complementarios. Las operaciones de inventario se ejecutan en segundo plano desde Swing y son de solo lectura.

## Funciones incluidas en esta actualización

- **15 File & Resource Manager:** exploración local de archivos del proyecto, filtros y apertura de recursos desde su ventana dedicada.
- **16 UI Designer & Interface Builder:** inventario de recursos FXML, XML, HTML, CSS, SCSS, SVG y archivos de estilo. El editor visual de arrastrar y soltar sigue pendiente.
- **17 Terminal Manager:** terminal integrada existente; no ejecuta comandos automáticamente.
- **18 Build & Release Manager:** interfaz de compilación manual existente; requiere confirmación antes de ejecutar herramientas.
- **19 Debugger Manager:** punto de entrada de depuración existente; soporte avanzado por lenguaje pendiente.
- **20 Testing Manager:** ejecución manual de pruebas existente; esta entrega no ejecuta pruebas.
- **21 Code Quality Manager:** detección de herramientas existente; análisis real por lenguaje pendiente.
- **22 Environment Manager:** detección local de herramientas y versiones existente.
- **23 Dependency Manager:** detecta manifiestos Maven, Gradle, Python, PHP, Node, Rust y C/C++; no instala ni actualiza dependencias.
- **24 Git Manager:** operaciones Git manuales existentes.
- **25 Backup & Recovery Manager:** copia de seguridad existente; recuperación avanzada pendiente.
- **26 Database Manager:** inventaría archivos SQLite/DB y scripts SQL; no abre bases de datos ni ejecuta consultas.
- **27 API Manager:** localiza especificaciones OpenAPI/Swagger y colecciones Postman.
- **28 Documentation Manager:** localiza documentación y notas de versión habituales.
- **29 Report Generator:** genera un informe textual local con distribución por extensiones y listado de archivos.
- **30 Search & Index:** índice temporal de contenido local, reconstruible en memoria, con búsqueda por texto, límites de archivos/tamaño y exclusión de carpetas generadas. No persiste ni actualiza incrementalmente el índice.
- **31 Workflow & Automation:** localiza definiciones de workflows/automatización; no las ejecuta.
- **32 TaskFlow:** detecta TODO, FIXME y XXX en archivos de texto, indicando archivo y línea. No es todavía un tablero persistente de tareas.
- **33 Project Builder:** detecta tipos de proyecto por sus manifiestos. La generación de proyectos/carpetas sigue pendiente.
- **34 Service Manager:** localiza archivos de servicios, Dockerfile y Compose; no inicia, detiene ni modifica servicios.
- **35 Update Manager:** localiza metadatos de versión y changelog; no contacta servidores ni instala actualizaciones.
- **36 Environment & Profile Manager:** localiza archivos de configuración sin mostrar valores ni secretos; la edición/activación de perfiles sigue pendiente.
- **37 Performance & Resource Manager:** ordena archivos por tamaño y calcula el tamaño inventariado. No mide CPU/RAM de procesos.
- **38 Analytics & Insights:** resume cantidad de archivos por extensión y tamaño total; no recopila telemetría.
- **39 Extension & Plugin Manager:** localiza paquetes/extensiones; no carga, verifica ni instala complementos.

## Límites técnicos y seguridad

- Los análisis recorren hasta 8 niveles y un máximo de 12.000 archivos, excluyendo carpetas de dependencias, compilación y control de versiones.
- Los archivos de texto se leen con un límite de 1 MB por archivo.
- Los análisis se ejecutan en `SwingWorker`, no en el hilo de interfaz.
- No se siguen enlaces simbólicos de forma intencional, no se ejecutan scripts, código, SQL ni servicios.
- Los archivos `.env` no se leen ni se muestran; solo se puede listar el ejemplo `.env.example`.
- Cloud & Sync, Collaboration y Marketplace siguen siendo puntos de integración no conectados: no hay cuentas, red, sincronización ni descargas.

## Validación

Se añadieron cinco pruebas JUnit para TaskFlow, Dependency Manager, Profile Manager, Project Builder y Report Generator. **No se ejecutaron** en esta preparación. No se afirma que el proyecto compile ni que todos los módulos estén completos para producción. La auditoría integral de Claude queda para el final del desarrollo, según la decisión del proyecto.


## Corrección posterior: cobertura y módulo 30

La matriz anterior contenía estados contradictorios y no distinguía correctamente los módulos 13 y 30. El 13 es la búsqueda interactiva con salto a línea; el 30 es ahora un servicio de indexación temporal independiente (`ProjectIndexService`) y aparece en el menú Herramientas. Se añadieron tres pruebas JUnit para indexación, exclusión de `target` y consulta vacía. No se ejecutaron.

La revisión confirma que los módulos 16, 23, 26–29 y 31–39 siguen siendo parciales; sus brechas están descritas en `MATRIZ_DE_IMPLEMENTACION.md`. Los módulos 40–42 (Marketplace, Cloud & Sync y Collaboration) no pertenecen al bloque 15–39 y siguen sin conexión externa real. No se declara ningún módulo como terminado para producción.
