# Nexaris Studio — Matriz de implementación de los 47 sistemas

Esta matriz es el tablero de control del producto. El estado inicial refleja únicamente lo descrito en el código y documentación del paquete recibido; no equivale a una auditoría de ejecución ni a pruebas recién realizadas.

Estados: **Base presente** = hay código inicial; **Parcial** = existe una primera función con límites; **Pendiente** = no hay implementación suficiente; **Futuro** = reservado para una versión posterior.

| # | Sistema | Estado corregido | Lo que realmente existe / brecha principal |
|---:|---|---|---|
| 1 | Application Launcher | Base presente | Inicio Swing; falta endurecer ciclo de vida y errores. |
| 2 | Configuration Manager | Base presente | Configuración JSON; faltan migraciones y pruebas de escritura atómica. |
| 3 | Logging Manager | Base presente | Registro básico; faltan rotación y pruebas de concurrencia. |
| 4 | Module Manager | Base presente | Registro/ciclo básico; faltan dependencias y aislamiento completo. |
| 5 | Event Manager | Base presente | Bus local; faltan contratos tipados y pruebas de carga. |
| 6 | Communication Manager | Parcial | Mensajes JSON y enrutamiento local; sin transporte entre procesos. |
| 7 | Security Manager | Parcial | Política y auditoría base; falta integrar confirmaciones a todas las acciones UI. |
| 8 | Workspace & Window Manager | Parcial v1 | Layout básico y terminal flotante; falta docking múltiple. |
| 9 | Theme & Appearance Manager | Parcial v1 | Claro/oscuro, acentos y persistencia; falta editor y auditoría de contraste. |
| 10 | Notification & Event Center | Parcial v1 | Historial, filtros y acciones básicas; faltan reglas extensibles. |
| 11 | Code Editor | Parcial | Editor básico; falta guardado robusto, pestañas y recuperación. |
| 12 | Code Intelligence Manager | Parcial | Ayudas de edición iniciales; faltan proveedores por lenguaje. |
| 13 | Search & Navigation Manager | Parcial funcional | Búsqueda textual interactiva y salto a línea; no reemplaza al índice dedicado. |
| 14 | Project Manager | Parcial | Apertura/gestión inicial; faltan recientes y validación avanzada. |
| 15 | File & Resource Manager | Parcial funcional | Inventario, filtros y apertura de texto; no ofrece operaciones CRUD. |
| 16 | UI Designer & Interface Builder | Parcial exploratorio | Inventario de recursos UI; no existe diseñador visual drag-and-drop. |
| 17 | Terminal Manager | Parcial | Sesiones CMD/PowerShell; faltan robustez/cancelación y límites de procesos. |
| 18 | Build & Release Manager | Parcial | Lanzamiento manual de builds; faltan perfiles y cancelación sólida. |
| 19 | Debugger Manager | Parcial | Depuración inicial Java/jdb; faltan otros lenguajes. |
| 20 | Testing Manager | Parcial | Ejecución Maven manual; faltan Gradle y resultados estructurados. |
| 21 | Code Quality Manager | Parcial | Detección de herramientas; falta ejecutar analizadores y parsear resultados. |
| 22 | Environment Manager | Parcial | Consulta de versiones; faltan perfiles de toolchain. |
| 23 | Dependency Manager | Parcial | Detecta manifiestos; no construye árbol ni resuelve dependencias. |
| 24 | Git Manager | Parcial | Estado/rama/historial/diff y add/commit confirmados; faltan operaciones avanzadas. |
| 25 | Backup & Recovery Manager | Parcial | Backup ZIP y verificación; restauración segura pendiente. |
| 26 | Database Manager | Parcial | Inventario de DB/SQL; no abre SQLite ni ofrece explorador de tablas. |
| 27 | API Manager | Parcial | Detecta especificaciones; no visualiza OpenAPI ni ejecuta peticiones. |
| 28 | Documentation & Knowledge Manager | Parcial | Inventario de documentación; falta vista previa/navegación. |
| 29 | Report Generator | Parcial | Genera informe textual en pantalla; exportación a archivo pendiente. |
| 30 | Search & Index Service | Base funcional local | Nuevo índice textual temporal, reconstruible y acotado; falta persistencia incremental. |
| 31 | Workflow & Automation Manager | Parcial | Detecta definiciones; no diseña ni ejecuta workflows. |
| 32 | TaskFlow / Task Manager | Parcial | Detecta TODO/FIXME/XXX; falta tablero persistente de tareas y estados. |
| 33 | Project Builder | Parcial | Detecta tipos de proyecto; falta previsualización y generación de plantillas. |
| 34 | Service Manager | Parcial | Inventario de definiciones; no controla servicios. |
| 35 | Update Manager | Futuro seguro | Solo localiza metadatos; actualización firmada/rollback no implementados. |
| 36 | Environment & Profile Manager | Parcial | Localiza perfiles sin exponer secretos; no crea/activa entornos aislados. |
| 37 | Performance & Resource Manager | Parcial | Inventario de tamaños; no mide CPU/RAM de procesos. |
| 38 | Analytics & Insights Manager | Parcial | Estadísticas locales de archivos; no hay analítica temporal. |
| 39 | Extension & Plugin Manager | Parcial funcional | Inspecciona archivos ZIP/JAR/VSIX/NexPlugin y busca manifiestos sin extraer ni ejecutar; faltan firma, sandbox y API de carga. |
| 40 | Marketplace Manager | Parcial local v1 | Catálogo local con búsqueda interactiva; no hay catálogo remoto, firma de paquetes ni instalación. |
| 41 | Cloud & Sync Manager | Parcial de previsualización v1 | Vista previa local acotada, excluye carpetas de salida y archivos habituales de secretos; no hay proveedor, transferencia ni resolución de conflictos. |
| 42 | Collaboration Manager | Parcial local v1 | Interfaz para participantes de sesión y notas en memoria; faltan identidad, servidor, persistencia y sincronización multiusuario. |
| 43 | Remote Development Manager | Parcial de perfiles v1 | Formulario valida perfiles SSH/SFTP en memoria; no conecta ni almacena credenciales. Falta cliente remoto seguro. |
| 44 | Localization Manager | Parcial inicial | Diccionario de textos ES/EN y selector de Locale en el servicio; faltan catálogos completos y conexión a todas las pantallas. |
| 45 | Accessibility Manager | Parcial inicial | API Swing para escala de texto no acumulativa y alto contraste con restauración de valores previos; faltan controles visibles globales y auditoría teclado/foco/contraste. |
| 46 | Help & Onboarding Center | Parcial inicial | Seis temas de ayuda y búsqueda por categoría/texto; falta guía interactiva contextual y progreso persistente. |
| 47 | Crash & Diagnostics Manager | Parcial funcional v1 | Captura errores no controlados en memoria, genera diagnóstico del sistema, redacta credenciales habituales (incluidos valores entrecomillados) y exporta solo a pedido; sin envío automático ni persistencia del crash. |

**Alcance de esta corrección:** la matriz se actualizó con las bases reales incorporadas para los módulos 39–47. Ninguno se marca como terminado para producción.

## Regla de actualización

Claude debe cambiar el estado solo después de inspeccionar la implementación. Para marcar una función como completada debe aportar archivos, pruebas ejecutadas y resultado. Si no puede ejecutar pruebas, debe indicar **“pendiente de verificación”**, nunca asumir que pasan.


## Entrega de implementación — 2026-12-06

Se incorporó una primera implementación funcional de backend para los módulos 6 y 7:

- **Communication Manager:** sobre de mensaje inmutable con versión de esquema, ID único, origen/destino/tipo, marca temporal y payload JSON; codec JSON; suscripciones locales por módulo; enrutamiento; contadores de entregas/fallos e integración con EventManager. No abre sockets ni inicia procesos.
- **Security Manager:** clasificación de operaciones, solicitud auditable, decisión explícita, proveedor de confirmación inyectable y registro de auditoría sin secretos. Las operaciones de lectura/vista previa no requieren confirmación; las operaciones modificadoras o externas quedan denegadas si el proveedor no aprueba. El gestor evalúa y registra: no ejecuta la operación solicitada.
- **Pruebas JUnit añadidas:** enrutamiento, serialización JSON, destino inexistente, lectura sin confirmación y rechazo de operación destructiva. **No ejecutadas** en esta entrega.

Estado: ambos módulos continúan como **Parcial** hasta integrar la confirmación con Swing, definir límites de tamaño/carga y ejecutar las pruebas en el entorno del usuario.


## Entrega ampliada — módulos 8, 9 y 10 — 2026-12-06

Se amplió la primera implementación para completar una base funcional de uso diario dentro del alcance actual de la interfaz Swing:

- **Workspace & Window Manager:** guarda y recupera el nombre del espacio, divisor y visibilidad del panel de terminal en JSON; escritura temporal con reemplazo atómico y validación al cargar; el diálogo aplica el layout cargado. La terminal puede desacoplarse en una ventana flotante y volver a acoplarse; esa posición también se guarda. El docking arbitrario de múltiples paneles y la gestión avanzada de ventanas siguen siendo ampliaciones.
- **Theme & Appearance Manager:** temas claro/oscuro FlatLaf, cuatro acentos (azul, violeta, verde y naranja), actualización de ventanas abiertas, preferencias JSON persistentes y compatibilidad de lectura con el antiguo archivo de modo simple. Incluye notificación a observadores. No incluye editor de temas ni auditoría completa de contraste/accesibilidad.
- **Notification & Event Center:** historial JSON persistente, límite de capacidad, filtros por texto/nivel/no leídas, agrupación por título+nivel, marcado individual/masivo, acciones contextuales para marcar/copiar, limpieza, contador actualizado en el menú, eventos y observadores. La carga valida el historial antes de activar la escritura para no sobrescribir un archivo dañado.
- **Pruebas JUnit añadidas/ampliadas:** persistencia y filtros de notificaciones, lectura de preferencias nuevas y antiguas, validación de layouts y preservación del estado ante JSON dañado. **No ejecutadas**, por lo que quedan pendientes de verificación en el equipo del usuario.

**Estado honesto:** los tres módulos cuentan con una implementación funcional de alcance v1 para la interfaz actual. Siguen pendientes el docking avanzado de múltiples paneles, el editor de temas y la auditoría de accesibilidad, además de ampliar las acciones de notificación. No se declara la entrega como probada.


## Actualización de implementación — 2026-12-06

- **Search & Navigation Manager (módulo 13): Parcial funcional.** Búsqueda local de texto, filtro opcional por mayúsculas, resultados con archivo/línea, apertura y navegación desde el resultado. Límites de memoria y exclusión de carpetas de salida. Pruebas JUnit añadidas, pendientes de ejecución.


## Corrección de cobertura — revisión estática del ZIP

Se detectó una discrepancia: la matriz anterior marcaba el módulo 13 como pendiente aunque ya existía `ProjectSearchService` y su diálogo; también describía el módulo 30 como pendiente pese a que la entrega lo confundía con la búsqueda interactiva del 13. Se separaron ambos: el 13 es búsqueda interactiva y el 30 ahora dispone de `ProjectIndexService`, un índice temporal reconstruible en memoria con límites de archivos/tamaño y exclusión de carpetas generadas. Se añadió entrada en Herramientas y pruebas JUnit para el servicio.

La revisión confirma que los módulos 15–39 tienen al menos una entrada o capacidad inicial documentada, pero varios son inventarios/analizadores, no módulos completos. Permanecen brechas relevantes en 16, 23, 26–29 y 31–39, detalladas en la tabla. Cloud & Sync, Collaboration y Marketplace (40–42) no están conectados y no se presentan como terminados.

**Verificación:** ZIP de origen íntegro; revisión de fuentes y documentación. No se ejecutaron Maven ni JUnit, por lo que compilación y pruebas quedan pendientes.


## Entrega de módulos 39–46 — base funcional integrada

- **39 Extension & Plugin Manager:** inspecciona paquetes ZIP/JAR/VSIX/NexPlugin y detecta manifiestos Nexaris sin extraer, cargar ni ejecutar código.
- **40 Marketplace Manager:** catálogo local de fichas de ejemplo con búsqueda; no descarga ni instala paquetes.
- **41 Cloud & Sync Manager:** previsualiza archivos en streaming, limita el inventario y excluye `.env`, claves/credenciales habituales y carpetas generadas; no hay transferencia de red.
- **42 Collaboration Manager:** modelo local de participantes/roles y notas en memoria; no invita usuarios ni comparte información.
- **43 Remote Development Manager:** valida perfiles SSH/SFTP en memoria; no abre conexiones ni guarda secretos.
- **44 Localization Manager:** diccionario inicial español/inglés y selección de Locale; la traducción completa de todas las pantallas queda pendiente.
- **45 Accessibility Manager:** API Swing para escala de texto y alto contraste; faltan controles globales y auditoría completa.
- **46 Help & Onboarding Center:** seis temas integrados y búsqueda por texto/categoría; falta recorrido interactivo persistente.

Se añadieron siete pruebas JUnit de estos servicios. **No se ejecutaron** en esta entrega. Los módulos 40–46 ya tienen clases de servicio y aparecen en Herramientas, pero continúan parciales por los límites indicados.


## Cierre del módulo 47 y revisión estática global — 2026-12-06

Se incorporó **Crash & Diagnostics Manager**: captura el último error no controlado en memoria, permite generar un informe del sistema, limita la traza, redacta patrones habituales de credenciales y permite exportar un TXT solo cuando la persona lo solicita. No se guarda automáticamente, no incluye variables de entorno ni archivos del proyecto y no transmite información. La exportación usa creación exclusiva para no sobrescribir un archivo existente.

La revisión estática abarcó los 47 sistemas representados en el paquete integrado, sus servicios, diálogos, launcher, configuración, seguridad, búsqueda, archivos, workspace, comunicación, registro y documentación. Se verificó la integración del nuevo acceso en Herramientas y se añadieron pruebas JUnit para el módulo 47. También se confirmó que los módulos 40–46 siguen siendo bases parciales, no servicios completos de nube, colaboración, marketplace, conexión remota, localización global o accesibilidad completa.

**Hallazgo de alcance:** la solución es una plataforma v1 modular, no un IDE de producción con los 47 módulos completos. La matriz conserva las brechas reales por módulo y evita marcar como terminadas las funciones que solo tienen inventario, detección o prototipo.

**Verificación pendiente:** no se ejecutaron Maven, compilador Java ni JUnit. La revisión fue estática y el ZIP se verificó estructuralmente; la compilación y las pruebas reales requieren autorización expresa antes de ejecutarlas en cualquier equipo.
