# Nexaris Studio — Plan maestro de producto y desarrollo

**Empresa:** Nexaries Technologies  
**Producto:** Nexaris Studio  
**Lema:** Una aplicación. Todo integrado.  
**Objetivo de producto:** plataforma de desarrollo modular para Java, Python, PHP, C y C++.

> Este documento define el alcance y el orden de trabajo. No significa que las funciones enumeradas ya estén implementadas. El estado real debe actualizarse con evidencia de código, pruebas y documentación.

## 1. Visión

Nexaris Studio será un entorno integrado de desarrollo (IDE) que reúna edición de código, proyectos, terminal, control de versiones, compilación, depuración, pruebas, calidad, dependencias, bases de datos, documentación y herramientas de productividad. Debe mantener una experiencia coherente y ser razonablemente liviano, especialmente en equipos modestos.

## 2. Principios obligatorios

- Modularidad: cada sistema tiene responsabilidades e interfaces claras.
- Ligereza: cargar servicios y procesos solo cuando se necesiten; evitar servicios residentes innecesarios.
- Transparencia: mostrar qué hace cada acción y qué herramienta externa requiere.
- Control del usuario: no instalar, borrar, sobrescribir, publicar, sincronizar ni ejecutar tareas potencialmente modificadoras sin confirmación clara.
- Seguridad: validar rutas, entradas y procesos; no guardar secretos en texto plano; no ejecutar contenido de extensiones sin permisos.
- Resiliencia: una falla de un módulo no debe cerrar todo el IDE.
- Portabilidad: Windows primero; Linux después; macOS sujeto a compatibilidad y pruebas.
- Honestidad de estado: no mostrar una función como terminada si solo existe una pantalla, detector o prototipo.

## 3. Plataforma y tecnologías

| Área | Decisión / dirección |
|---|---|
| Lenguaje principal | Java |
| Interfaz | Java Swing + FlatLaf |
| Construcción | Maven para Nexaris; CMake para proyectos C/C++ cuando corresponda |
| Editor | Editor integrado ligero; integración avanzada con Neovim por RPC evaluada como componente opcional |
| Configuración | JSON validado |
| Datos locales | SQLite cuando haga falta persistencia estructurada; JSON para preferencias simples |
| Registros | Logs locales con niveles, rotación y límites |
| Comunicación interna | Interfaces Java y eventos; JSON/JSON-RPC para integraciones desacopladas |
| Herramientas externas | Procesos separados, salida capturada, cancelación y límites de tiempo |
| Control de versiones | Git CLI inicialmente, integración más profunda por etapas |

Las versiones concretas de Java, Maven, FlatLaf y bibliotecas deben fijarse y documentarse en `pom.xml` y en la documentación de compilación. No incorporar dependencias sin justificar su peso, licencia y mantenimiento.

## 4. Arquitectura propuesta

1. **Presentación:** ventana principal, menús, paneles, editor, diálogos, temas y layouts.
2. **Core Engine:** inicio/cierre, configuración, logs, eventos, registro y ciclo de vida de módulos, seguridad y comunicación.
3. **Servicios de plataforma:** proyectos, archivos, procesos, detección de herramientas, almacenamiento, tareas en segundo plano y notificaciones.
4. **Módulos de producto:** Git, build, debugger, testing, dependencias, bases de datos, documentación y demás gestores.
5. **Adaptadores por lenguaje/herramienta:** Java/JDI, C/C++/GDB, Python/debugpy, PHP/Xdebug y herramientas de build/calidad.

Los módulos deben depender de interfaces del Core, no de la ventana principal. Las operaciones largas no deben ejecutarse en el hilo de eventos Swing (EDT). Toda tarea larga debe exponer progreso, resultado, error y cancelación cuando sea técnicamente posible.

## 5. Catálogo completo de sistemas

Los estados siguientes son objetivos del producto, no afirmaciones de implementación. Claude debe auditarlos contra el repositorio y mantener una matriz real de estado.

### A. Núcleo y experiencia principal

1. **Application Launcher:** inicio/cierre ordenado, recuperación ante errores y ciclo de vida.
2. **Configuration Manager:** preferencias, validación, valores predeterminados y migraciones.
3. **Logging Manager:** logs estructurados, niveles, rotación y visor.
4. **Module Manager:** registro, dependencias, carga/descarga y estados.
5. **Event Manager:** publicación/suscripción y aislamiento de errores de listeners.
6. **Communication Manager:** contratos entre módulos, mensajes y errores.
7. **Security Manager:** permisos, validación, almacenamiento seguro de secretos y auditoría.
8. **Workspace & Window Manager:** paneles acoplables/flotantes, pestañas, layouts guardables y restauración.
9. **Theme & Appearance Manager:** tema oscuro/claro, acentos, tipografía y accesibilidad.
10. **Notification & Event Center:** notificaciones internas, historial y preferencias.

### B. Edición y navegación

11. **Code Editor:** edición, pestañas, codificación, detección de cambios y guardado seguro.
12. **Code Intelligence Manager:** resaltado, indentación, autocompletado, diagnósticos y LSP progresivo.
13. **Search & Navigation Manager:** búsqueda global, reemplazo, símbolos, referencias e ir a línea.
14. **Project Manager:** crear, abrir, organizar y reconocer proyectos de distintos lenguajes.
15. **File & Resource Manager:** exploración, operaciones de archivos con confirmación y exclusiones configurables.
16. **UI Designer & Interface Builder:** diseñador visual por lenguaje/framework, inicialmente limitado a formatos soportados; no prometer diseñador universal.

### C. Ejecución y ciclo de desarrollo

17. **Terminal Manager:** sesiones CMD/PowerShell/Bash según sistema, perfiles, pestañas y cierre controlado.
18. **Build & Release Manager:** Maven/Gradle/CMake y perfiles de compilación; empaquetado progresivo.
19. **Debugger Manager:** Java/JDI o jdb primero; GDB, debugpy y Xdebug por adaptadores.
20. **Testing Manager:** JUnit, CTest/GoogleTest, pytest y PHPUnit según disponibilidad.
21. **Code Quality Manager:** Checkstyle/SpotBugs/PMD, Ruff/mypy/Bandit, PHPStan/PHPCS, Cppcheck/Clang-Tidy.
22. **Environment Manager:** detección de runtimes, compiladores, SDK y versiones; detectar no equivale a configurar o instalar.
23. **Dependency Manager:** lectura de manifiestos, árbol de dependencias, vulnerabilidades/licencias cuando exista fuente confiable; cambios siempre confirmados.
24. **Git Manager:** estado, diff, historial, ramas, commits, remotos, push/pull, merge y resolución de conflictos con confirmaciones.
25. **Backup & Recovery Manager:** copias verificables, restauración a destino elegido, vista previa y protección contra sobrescritura.

### D. Datos, servicios y documentación

26. **Database Manager:** conexiones configurables, exploración de esquemas, consultas y resultados; SQL modificador con advertencias y confirmación.
27. **API Manager:** OpenAPI/Swagger, colecciones, pruebas y documentación de endpoints; secretos protegidos.
28. **Documentation & Knowledge Manager:** Markdown, documentación técnica, generación y navegación entre código y documentos.
29. **Report Generator:** informes de compilación, pruebas, calidad, dependencias y documentación exportables.
30. **Search & Index Service:** índices locales opcionales, reconstruibles y excluibles.

### E. Productividad y automatización

31. **Workflow & Automation Manager:** tareas configurables, disparadores y pasos visibles; no ejecutar flujos desconocidos automáticamente.
32. **TaskFlow / Task Manager:** tareas de desarrollo, listas, estados y asociación a proyectos.
33. **Project Builder:** plantillas y generación de estructuras con vista previa.
34. **Service Manager:** administrar procesos/servicios auxiliares que Nexaris haya iniciado; no modificar servicios del sistema sin autorización.
35. **Update Manager:** comprobar actualizaciones, validar firma/integridad, mostrar cambios y pedir autorización antes de actualizar; backup y rollback.
36. **Environment & Profile Manager:** perfiles por proyecto, variables temporales y configuración aislada.
37. **Performance & Resource Manager:** consumo de CPU/RAM, tiempos y diagnósticos locales; límites y telemetría desactivada por defecto.
38. **Analytics & Insights Manager:** estadísticas locales opt-in, sin envío automático de datos.

### F. Extensibilidad y colaboración

39. **Extension & Plugin Manager:** catálogo, permisos, compatibilidad, firma y desinstalación reversible.
40. **Marketplace Manager:** catálogo de extensiones y plantillas; publicación/descarga solo tras revisión y confirmación.
41. **Cloud & Sync Manager:** sincronización opcional, conflictos explícitos, cifrado y selección de carpetas; no subir proyectos por defecto.
42. **Collaboration Manager:** colaboración remota, invitaciones, permisos y presencia; requiere backend y modelo de seguridad antes de implementarse.
43. **Remote Development Manager:** conexión a entornos remotos mediante adaptadores seguros y consentimiento explícito.

### G. Calidad de producto y accesibilidad

44. **Localization Manager:** idioma de interfaz y formatos regionales.
45. **Accessibility Manager:** navegación por teclado, contraste, escalado y lectores de pantalla.
46. **Help & Onboarding Center:** ayuda contextual, documentación y diagnóstico de instalación.
47. **Crash & Diagnostics Manager:** informes locales de fallos con revisión del usuario antes de compartirlos.

## 6. Alcance por versiones

### 1.0 — Plataforma local estable

- Core Engine robusto y probado.
- Interfaz principal, Workspace básico y temas.
- Project Manager y Code Editor utilizables.
- Terminal y Git básicos.
- Build, Debugger y Testing iniciales para Java/Maven.
- Environment y Code Quality con detección y primeras integraciones.
- Dependency, Database, Documentation y API en capacidades locales iniciales.
- Backup/Recovery con restauración segura.
- Logs, configuración, seguridad básica, documentación y pruebas.

### 1.1 — Flujo de desarrollo

- Git avanzado, depuración y testing ampliados.
- Ejecución real de herramientas de calidad por lenguaje.
- Dependencias con vista de árbol y operaciones controladas.
- Perfiles de build y reportes.

### 1.2 — Datos y documentación

- Database Manager con adaptadores y consultas seguras.
- API Manager ampliado.
- Generación de documentación y reportes.
- Recuperación con vista previa y validación.

### 1.5 — Productividad

- Workflows, tareas, plantillas, perfiles y diseñador UI acotado a tecnologías concretas.
- Mejoras de rendimiento, accesibilidad y localización.

### 2.0 — Ecosistema conectado

- Marketplace y extensiones firmadas.
- Cloud & Sync, Collaboration y Remote Development con backend seguro.
- Analítica opcional y automatización avanzada.

Las versiones son hitos orientativos. No se debe prometer una fecha sin estimación técnica y pruebas.

## 7. Criterios de aceptación para cada módulo

Un módulo solo puede marcarse como **completo** cuando:

1. Tiene alcance y limitaciones documentados.
2. Está conectado al Core mediante interfaces estables.
3. La interfaz muestra estados, errores y confirmaciones correctas.
4. Las tareas largas no bloquean Swing.
5. Tiene pruebas unitarias y, cuando aplique, pruebas de integración.
6. Maneja rutas inválidas, herramientas ausentes, cancelación y fallos externos.
7. No instala ni modifica datos sin autorización.
8. README/documentación refleja la función real.
9. Compila y supera las pruebas en un entorno documentado.

Estados permitidos: **No iniciado**, **Diseño**, **Prototipo**, **Implementación**, **Integrado**, **Probado**, **Completo**. Un detector o una pantalla no equivale a integración completa.

## 8. Rendimiento y compatibilidad

- Evitar frameworks pesados y dependencias duplicadas.
- Cargar módulos bajo demanda.
- Limitar concurrencia y memoria de tareas.
- Evitar indexar carpetas enormes sin exclusiones y cancelación.
- No iniciar servidores, terminales ni procesos en segundo plano al arrancar salvo decisión explícita.
- Probar al menos en el equipo objetivo modesto y en un equipo de referencia más potente.
- Documentar diferencias entre Windows, Linux y macOS; no declarar soporte multiplataforma sin pruebas.

## 9. Seguridad y operaciones delicadas

Acciones delicadas: ejecutar comandos/builds/tests, instalar/actualizar/quitar dependencias, escribir SQL, modificar archivos en lote, restaurar backups, push/pull/merge, sincronizar, instalar extensiones y actualizar Nexaris. Deben presentar alcance, destino y efectos, y requerir confirmación. Nunca ejecutar comandos destructivos generados automáticamente ni ocultar procesos.

## 10. Orden recomendado de trabajo

1. Auditoría completa y mapa de arquitectura real.
2. Corregir compilación, pruebas y problemas del Core.
3. Estabilizar UI, Workspace, proyectos y editor.
4. Completar Terminal, Git, Build, Debugger y Testing.
5. Integrar Code Quality, Environment y Dependency.
6. Completar Backup/Recovery y Database.
7. Completar Documentation, API y Report Generator.
8. Desarrollar productividad, automatización y diseñador UI.
9. Diseñar backend y modelo de seguridad antes de Cloud, Collaboration, Marketplace y Remote Development.
10. Pruebas de rendimiento, accesibilidad, compatibilidad, empaquetado y documentación de lanzamiento.

## 11. Instrucciones para Claude

Trabaja sobre el repositorio existente y conserva el historial Git. Primero inspecciona el proyecto y presenta:

- árbol de archivos;
- arquitectura actual y dependencias;
- tabla por módulo con estado real y evidencia (clases, métodos, tests);
- errores/riesgos encontrados;
- plan por etapas, con archivos que propone crear/modificar;
- estimación de complejidad y dependencias externas.

No empieces a cambiar código hasta que el usuario apruebe el plan. No elimines archivos ni reescribas módulos completos sin justificarlo. No añadas dependencias grandes sin explicar su necesidad, peso y licencia. No declares una función terminada sin pruebas. Mantén cambios pequeños, revisables y con commits separados por etapa.

### Uso de Git

El usuario proporcionará los comandos de Git y decidirá cuándo ejecutarlos. Claude puede proponer comandos y explicar su efecto, pero no debe hacer push, cambiar ramas, reescribir historial, borrar archivos ni ejecutar operaciones destructivas por iniciativa propia. Antes de cualquier comando que modifique el repositorio, mostrar el comando exacto y esperar autorización.

## 12. Definición de terminado

Nexaris Studio 1.0 estará listo para publicación cuando el alcance 1.0 esté implementado de forma real, compile desde un clon limpio, pase las pruebas, tenga documentación de requisitos/instalación/uso, no incluya secretos, tenga licencias revisadas y haya sido probado en los sistemas operativos declarados. Los módulos de versiones posteriores pueden seguir figurando en el catálogo como roadmap, claramente etiquetados.
