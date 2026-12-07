# Nexaris Studio 1.0.0 — Nexaries Technologies

Empresa: Nexaries Technologies - Versión del paquete: 1.0.0 (preparación de distribución)

## Preparacion en Windows
1. Descomprime `nexaris-studio.zip`.
2. Descomprime `apache-maven-3.10.2-bin.zip` en la misma carpeta donde quedo `nexaris-studio`.
   Deben quedar como carpetas hermanas: `nexaris-studio` y `apache-maven-3.10.2`.
3. Asegurate de tener Java 17 o superior disponible.
4. Cuando decidas probarlo, ejecuta `compilar.bat`. Maven descargara las dependencias del proyecto si hace falta.
5. Si la compilacion y las pruebas terminan correctamente, ejecuta `ejecutar.bat`.

`compilar.bat` primero busca Maven en PATH, luego en la carpeta hermana `apache-maven-3.10.2` y por ultimo en la variable `MAVEN_HOME`. No requiere editar el archivo para la ubicacion recomendada.

## Requisitos
- Java 17 o superior (el proyecto compila con release 17).
- Apache Maven 3.10.2.
- Internet para descargar dependencias la primera vez.

## Estado
Este ZIP contiene las implementaciones iniciales de los módulos 1–47 y correcciones posteriores de revisión. La matriz de implementación y el informe `docs/REVISION_GLOBAL_MODULOS_01_47.md` describen el alcance real y las funciones que siguen siendo parciales. La revisión de este paquete incluyó compilación de sintaxis con stubs temporales para dependencias externas y comprobaciones manuales aisladas; **no se ejecutó Maven ni la suite JUnit completa**.


## Interfaz inicial
La aplicación abre una ventana Swing con tema oscuro FlatLaf. La ventana principal integra el Project Manager, terminal y accesos a las herramientas iniciales. Los módulos parciales se describen como tales en la matriz; esta versión todavía no representa la plataforma completa.


## Project Manager (primera versión funcional)

- Crear proyectos locales con estructura inicial `src/`, `docs/`, `README.md` y `.nexaris-project`.
- Abrir carpetas existentes como proyectos.
- Explorador de carpetas y archivos (hasta cinco niveles visibles).
- Crear archivos y carpetas dentro del proyecto.
- Abrir archivos de texto UTF-8 de hasta 2 MB, editarlos y guardarlos.
- Recordar y restaurar el último proyecto abierto mediante preferencias locales de Java.

Las operaciones sobre el disco ocurren únicamente cuando el usuario pulsa la acción correspondiente.


## Code Intelligence inicial
- Números de línea en el editor.
- Sangría automática al pulsar Enter.
- Tab inserta cuatro espacios.
- Atajos básicos de edición integrados.


## Terminal Manager inicial
- Terminal integrada en el panel inferior, accesible desde **Herramientas > Mostrar / ocultar terminal**.
- Sesiones independientes de CMD y PowerShell en pestañas.
- Entrada de comandos mediante el campo inferior; el comando se envía al presionar Enter.
- Salida y errores del proceso se muestran en el panel.
- Cierre individual de sesiones y cierre de procesos al salir de Nexaris Studio.
- La terminal no se inicia automáticamente ni ejecuta comandos por su cuenta.

**Nota:** la terminal ejecuta los comandos que escriba el usuario con los permisos de su cuenta de Windows. Usá únicamente comandos que conozcas y revisá su efecto antes de ejecutarlos.

## Git Manager (integración inicial)

Desde **Herramientas > Git Manager** podés seleccionar una carpeta de repositorio y consultar el estado, la rama actual, los últimos cinco commits y el resumen de diferencias. Requiere que Git esté instalado y disponible en `PATH`.

Las consultas son de solo lectura. Las acciones `git add -A` y `git commit` requieren confirmación explícita; el commit solicita un mensaje. Esta versión no ejecuta comandos Git arbitrarios ni realiza push, pull, merge o cambio de ramas.


## Build & Release Manager

Desde Herramientas se puede abrir el gestor de compilación para proyectos Maven, Gradle y CMake. La compilación es manual y requiere confirmación; el gestor muestra la salida y el código de finalización. Los scripts/plugins de build pueden ejecutar código y modificar archivos del proyecto.


## Debugger Manager (primera versión)

Desde **Herramientas > Debugger Manager** se puede iniciar una sesión inicial de depuración Java mediante `jdb`, incluido en el JDK. Requiere que el proyecto ya esté compilado y que sus clases principales estén en `target/classes`. Permite enviar un conjunto limitado de comandos de depuración; no acepta comandos de terminal arbitrarios. Iniciar la sesión ejecuta el programa, por lo que solicita confirmación. La integración de GDB, Python/debugpy y PHP/Xdebug queda para etapas posteriores.

## Testing Manager (inicial)
Desde **Herramientas > Testing Manager** se puede ejecutar manualmente `mvn test`
para el proyecto abierto. La ejecución requiere confirmación, ocurre en segundo
plano y muestra la salida de Maven. No se ejecutan pruebas al iniciar Nexaris.
Esta primera versión cubre proyectos Maven; Gradle y los runners específicos
por lenguaje quedan para una etapa posterior.

## Code Quality Manager (detección inicial)
Desde **Herramientas > Code Quality Manager** se puede comprobar si Checkstyle,
SpotBugs, PMD, Ruff, PHPStan, PHP_CodeSniffer, Cppcheck y Clang-Tidy están
presentes en el `PATH` del sistema. La detección consulta archivos locales: no
instala, descarga ni ejecuta herramientas y no modifica el proyecto. La
integración para ejecutar análisis y mostrar resultados se incorporará en una
etapa posterior, con confirmación explícita.

## Environment Manager (consulta inicial)
Desde **Herramientas > Environment Manager** se pueden consultar versiones de Java/Javac,
Python, PHP, GCC/G++, Clang/Clang++, CMake, Ninja, Maven y Gradle. La consulta no se
realiza al abrir la ventana: requiere pulsar el botón y confirmar. Solo ejecuta la
opción de versión de las herramientas detectadas en `PATH`, con un límite de tiempo;
no instala, descarga ni modifica archivos o configuraciones. Los resultados son
informativos y no garantizan que cada toolchain esté configurado para compilar.


## Backup & Recovery Manager (primera versión)
Desde **Herramientas > Backup & Recovery Manager** se puede crear manualmente una
copia ZIP del proyecto en una ubicación elegida por el usuario y verificar un ZIP
existente leyendo sus entradas. Se excluyen las carpetas `.git`, `target`, `build`
y `out`. La copia se crea fuera de la carpeta del proyecto para evitar incluirse
a sí misma. No se borran ni modifican los archivos originales. La restauración
automática queda pendiente; esta versión no sobrescribe proyectos al recuperar.

## Módulos complementarios (primera integración)

Se incorporaron diez entradas nuevas en **Herramientas**:

- **Dependency Manager:** localiza manifiestos de dependencias (Maven, Gradle, pip, Composer, npm, Cargo, Conan y vcpkg). No instala ni actualiza paquetes.
- **Database Manager:** localiza archivos SQLite habituales. No abre conexiones ni ejecuta SQL.
- **Documentation Manager:** localiza archivos de documentación comunes.
- **API Manager:** localiza especificaciones OpenAPI/Swagger y colecciones Postman.
- **Workflow & Automation Manager:** localiza definiciones de workflows y archivos de automatización; no ejecuta flujos.
- **Cloud & Sync Manager:** punto de entrada inicial; no conecta ni sincroniza.
- **Collaboration Manager:** punto de entrada inicial; no comparte ni transmite datos.
- **Marketplace Manager:** punto de entrada inicial; no descarga extensiones.
- **UI Designer & Interface Builder:** localiza recursos de interfaz; el diseñador visual editable queda pendiente.
- **Analytics & Insights Manager:** muestra un resumen local de archivos por extensión, sin telemetría.

Los análisis disponibles son manuales, locales y de solo lectura. Excluyen carpetas comunes de salida y dependencias (`.git`, `target`, `build`, `out`, `dist`, `node_modules`, `venv`, entre otras). Estos módulos son una primera base funcional, no una implementación completa de sus hojas de ruta.




## Workspace, Appearance y Notification Center (base funcional v1)

- **Workspace:** guarda y restaura el layout básico de la ventana (nombre, divisor y visibilidad de terminal) en `~/.nexaris/workspace.json`, con validación y escritura atómica. La terminal puede desacoplarse en una ventana flotante y volver a acoplarse; la posición se guarda.
- **Appearance:** permite tema claro/oscuro y acentos azul, violeta, verde y naranja. Guarda preferencias en `~/.nexaris/appearance.json` y lee preferencias antiguas que contenían solo `DARK` o `LIGHT`.
- **Notification Center:** conserva el historial en `~/.nexaris/notifications.json`, permite buscar por texto, filtrar por nivel y no leídas, agrupar avisos repetidos por título+nivel, marcar avisos y usar acciones contextuales para marcar/copiar. El archivo se valida antes de habilitar persistencia.

Siguen pendientes el docking avanzado de múltiples paneles, editor de temas y auditoría completa de accesibilidad. Las pruebas JUnit están añadidas pero no se ejecutaron en esta entrega.

## Plan maestro y trabajo con Claude

- `docs/PLAN_MAESTRO_NEXARIS_STUDIO.md`: visión, catálogo completo, arquitectura, roadmap y criterios de aceptación.
- `docs/GUIA_CLAUDE_GITHUB.md`: reglas de auditoría, desarrollo por etapas y control de Git.

## Documentación técnica ampliada

- `docs/ESPECIFICACION_TECNICA_FASE_1.md`: arquitectura lógica, contratos entre componentes, reglas de código, alcance funcional de 1.0, rendimiento, seguridad y orden de implementación.
- `docs/MATRIZ_DE_IMPLEMENTACION.md`: tablero de los 47 sistemas con estado inicial y próximo objetivo verificable.
- `docs/PROMPT_AUDITORIA_INICIAL_CLAUDE.md`: instrucción lista para Claude para auditar el repositorio sin modificar archivos ni ejecutar comandos.

Estos documentos amplían el plan; no significan que todas las funciones estén implementadas. La auditoría global con Claude se reserva para el final del desarrollo, según la decisión del usuario.


## Plan de desarrollo y contrato de módulos

- `docs/PLAN_DESARROLLO_POR_MODULOS.md`: orden de implementación, etapas, rendimiento, seguridad y flujo de entregas.
- `docs/CONTRATO_TECNICO_DE_MODULOS.md`: reglas de arquitectura, ciclo de vida, comunicación, procesos externos, persistencia y definición de terminado.

Estos documentos describen el diseño objetivo; no significan que todos los módulos estén implementados.


## Entrega de módulos 8–10

Esta entrega añade implementaciones iniciales de Workspace & Window Manager, Theme & Appearance Manager y Notification & Event Center. Incluye persistencia JSON del layout, preferencia persistente de tema claro/oscuro, centro de notificaciones en memoria e integración básica en la ventana principal. Consultá `docs/MATRIZ_DE_IMPLEMENTACION.md` para los límites exactos: los tres módulos permanecen en estado **Parcial** y las pruebas JUnit nuevas no fueron ejecutadas.

## Search & Navigation Manager (primera versión funcional)

Desde **Herramientas > Buscar en todo el proyecto** se puede buscar texto en archivos locales y abrir una coincidencia directamente en su línea. La búsqueda distingue mayúsculas de forma opcional, se ejecuta en segundo plano y es de solo lectura. Omite carpetas de salida/dependencias (`.git`, `target`, `build`, `node_modules`, `venv`, entre otras), enlaces simbólicos y archivos mayores a 1 MB; limita el recorrido a 5.000 archivos y 1.000 coincidencias para cuidar memoria y rendimiento. Los archivos que no sean UTF-8 se omiten. Se añadieron pruebas JUnit, pero no se ejecutaron.


## File & Resource Manager (primera versión funcional)

- Inventario local de archivos del proyecto con ruta relativa, tipo, tamaño y fecha de modificación.
- Filtro instantáneo por nombre o ruta e inclusión opcional de archivos ocultos.
- Lectura en segundo plano para mantener la interfaz receptiva.
- Omite carpetas generadas o voluminosas (`.git`, `target`, `.idea`, `.vscode`, `node_modules`) y limita el inventario a 5.000 archivos.
- Doble clic o botón para abrir archivos de texto compatibles en el editor integrado.
- Es una herramienta de consulta: no crea, modifica, elimina ni mueve recursos.
- Pruebas JUnit agregadas; pendientes de ejecución en el entorno del usuario.

## Módulos complementarios 15–39

Los analizadores de proyecto de Dependency, Database, Documentation, API, Workflow, UI Designer, Report Generator, TaskFlow, Project Builder, Service, Update, Profiles, Performance, Analytics y Extensions ofrecen inventarios locales de solo lectura. Consultá `docs/ENTREGA_MODULOS_15_39.md` para conocer exactamente qué hace cada módulo y qué funciones permanecen pendientes. Cloud & Sync, Collaboration y Marketplace todavía no se conectan a servicios externos.


## Revisión de cobertura y Search & Index (módulo 30)

Se incorporó `ProjectIndexService`: construye bajo demanda un índice textual temporal en memoria, busca coincidencias por línea y limita el recorrido a 2.000 archivos, ocho niveles, 256 KB por archivo y 16 MB totales; omite directorios de salida/dependencias y no sigue enlaces simbólicos. No escribe índice a disco ni transmite contenido. Está disponible desde Herramientas.

La matriz `docs/MATRIZ_DE_IMPLEMENTACION.md` fue contrastada con el contenido real del ZIP. Los módulos 1–47 tienen código base o funcionalidad inicial, pero varios siguen parciales y no deben considerarse terminados para producción. Los módulos 40–43 no tienen integración externa real; los límites de los módulos 44–47 están detallados en la matriz.


## Módulos 39–46 (base funcional integrada)

- Extension Manager inspecciona paquetes y manifiestos sin extraerlos ni ejecutarlos.
- Marketplace ofrece fichas locales de ejemplo y búsqueda; no instala extensiones.
- Cloud & Sync genera una vista previa local, excluyendo `.env` y carpetas generadas; no transmite datos.
- Collaboration ofrece modelo local de roles y notas, sin conexión multiusuario.
- Remote Development valida perfiles SSH/SFTP en memoria, sin conexión ni credenciales.
- Localization incluye textos base ES/EN; faltan traducciones completas de la interfaz.
- Accessibility incorpora escala de texto y alto contraste Swing; falta auditoría global.
- Help & Onboarding incorpora temas y búsqueda; falta recorrido interactivo persistente.

Las pruebas JUnit nuevas están añadidas, pero no ejecutadas. Estos módulos son parciales, no versiones de producción.


## Crash & Diagnostics Manager (módulo 47 — v1)

Desde **Herramientas > Crash & Diagnostics Manager** se puede consultar información básica de Java y del sistema. Los errores no controlados se conservan en memoria durante la sesión para incluirlos en el informe. El informe se exporta únicamente cuando el usuario lo solicita, en un TXT elegido por él; se redactan patrones habituales de credenciales y rutas personales. No se envía información, no se guardan informes automáticamente y no se sobrescriben archivos existentes.

## Revisión global de módulos 1–47

Se realizó una revisión estática de las fuentes integradas, se corrigieron incidencias encontradas y se comprobó que todas las fuentes principales y de prueba compilan sintácticamente usando stubs temporales para APIs externas (Gson, FlatLaf y JUnit). También se ejecutaron comprobaciones aisladas de Accessibility, Dependency Analyzer y Crash Diagnostics. **Esto no equivale a ejecutar Maven ni JUnit reales**: la compilación completa y las 89 pruebas siguen pendientes de verificación con las dependencias auténticas.


## Estado del paquete 1.0.0

Este paquete organiza la interfaz y ofrece primeras funciones locales para Marketplace (búsqueda del catálogo de ejemplo), Collaboration (notas en memoria), Remote Development (validación de perfiles SSH/SFTP) y Cloud & Sync (vista previa de archivos). Estas funciones **no** conectan servicios externos ni transfieren información.

Varios módulos siguen siendo parciales; consultá `docs/MATRIZ_DE_IMPLEMENTACION.md` antes de asumir que una función está terminada. No se incluye un JAR compilado porque la compilación y la suite de pruebas no se ejecutaron en este entorno.

### Verificación antes de usar o distribuir

1. Instalar Java 17 o superior y Apache Maven 3.10.2.
2. Ejecutar `compilar.bat`.
3. Confirmar que Maven termina con `BUILD SUCCESS`.
4. Solo entonces ejecutar `ejecutar.bat`.
5. Si falla, conservar la salida completa y los archivos de `target/surefire-reports` para corregir los errores.

El script de compilación ya no contiene rutas personales del equipo de desarrollo.
