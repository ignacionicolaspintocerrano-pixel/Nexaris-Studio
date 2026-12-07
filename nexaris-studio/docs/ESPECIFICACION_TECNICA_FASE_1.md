# Nexaris Studio — Especificación técnica de la Fase 1.0

**Empresa:** Nexaries Technologies  
**Producto:** Nexaris Studio  
**Estado:** especificación de implementación; no implica que las funciones descritas ya estén terminadas.

## 1. Objetivo de la Fase 1.0

Entregar una plataforma de desarrollo local, modular y estable para Windows, con una experiencia integrada y consumo moderado de memoria. La primera versión prioriza Java y Maven. Python, PHP, C y C++ deben poder reconocerse y administrarse progresivamente, pero no se anunciará soporte completo hasta que cada flujo tenga compilación/ejecución, diagnóstico y pruebas reales.

## 2. Arquitectura lógica

```text
Nexaris Studio (Swing + FlatLaf)
  ├─ Presentation / Workspace
  │   ├─ Main Window, Docking Layout, Panels, Themes
  │   └─ Dialogs and User Confirmations
  ├─ Application Services
  │   ├─ Project, Editor, Search, Terminal, Git
  │   ├─ Build, Debug, Testing, Quality
  │   └─ Dependencies, Database, API, Documentation
  ├─ Core Platform
  │   ├─ Module Registry and Lifecycle
  │   ├─ Event Bus and Service Interfaces
  │   ├─ Configuration, Logging, Security
  │   └─ Task Execution and Notifications
  └─ Adapters
      ├─ Java / Maven (first-class in 1.0)
      ├─ Python / PHP / C / C++ (progressive)
      └─ Optional external tools (separate processes)
```

### Reglas de dependencias

- `ui` puede depender de servicios de aplicación; los servicios no deben depender de clases Swing.
- `core` no debe importar paquetes de interfaz gráfica.
- Los módulos se comunican mediante interfaces pequeñas y eventos tipados; evitar referencias globales y dependencias circulares.
- Herramientas externas se ejecutan como procesos separados y nunca en el hilo de eventos de Swing.
- La configuración se valida al cargarla; valores inválidos deben producir un valor seguro por defecto y un aviso entendible.
- Ningún módulo debe ejecutar acciones de escritura o procesos modificadores durante el arranque.

## 3. Convenciones de código

- Mantener el paquete raíz `com.nexaries.nexaris` salvo migración justificada y documentada.
- Nombres de clases en PascalCase, métodos/campos en camelCase y constantes en MAYUSCULAS_CON_GUION_BAJO.
- Clases pequeñas, responsabilidades claras y excepciones específicas; no ocultar errores con bloques `catch` vacíos.
- No introducir frameworks grandes si una solución del JDK cubre el caso.
- Toda operación de E/S potencialmente lenta debe ejecutarse fuera del EDT y publicar resultados en el EDT.
- Usar `Path`/`Files` para rutas; manejar UTF-8 explícitamente.
- Limitar tamaños de archivos, tiempos de espera y cantidad de resultados en exploraciones.
- No guardar contraseñas, tokens ni secretos en texto plano.

## 4. Contratos mínimos entre componentes

### Módulos

Cada módulo debe declarar identificador estable, nombre visible, versión, capacidades, dependencias y estado. El ciclo de vida esperado es `DISCOVERED → RESOLVED → INITIALIZED → ACTIVE`, con estados de error y cierre controlado. Inicializar un módulo no debe ejecutar tareas de usuario.

### Eventos

Los eventos deben ser inmutables, tener tipo/nombre, fecha de creación y datos tipados. Los suscriptores no deben bloquear la interfaz. Los fallos de un suscriptor se registran sin impedir que los demás reciban el evento.

### Tareas en segundo plano

Cada tarea debe tener identificador, descripción, estado, progreso opcional, cancelación cuando sea segura y resultado/error. El usuario debe iniciar explícitamente tareas que ejecuten procesos o modifiquen archivos.

### Confirmaciones

Antes de una operación sensible, mostrar qué se hará, sobre qué ruta/proyecto, qué podría cambiar y si existe una forma de deshacerlo. No usar confirmaciones genéricas como “¿Continuar?” sin describir la acción.

## 5. Especificación funcional por área de la 1.0

| Área | Alcance mínimo de aceptación | Fuera de alcance inicial |
|---|---|---|
| Core / Module Manager | Registro, resolución de dependencias, ciclo de vida, errores visibles y cierre limpio | Marketplace y carga de extensiones no confiables |
| Configuration | Configuración local versionada, validación, valores por defecto y escritura atómica | Sincronización en la nube |
| Logging | Niveles, rotación/tamaño limitado, errores y contexto de módulo | Telemetría remota |
| Workspace | Ventana principal, paneles básicos, restauración segura del layout | Docking avanzado completo |
| Theme | Tema oscuro/claro, persistencia de preferencia y contraste legible | Editor visual de temas |
| Project Manager | Crear/abrir proyecto, árbol acotado, archivos y metadatos | Refactorizaciones complejas |
| Code Editor | Abrir/editar/guardar texto, UTF-8, pestañas, líneas, búsqueda y límite de tamaño | LSP completo para todos los lenguajes |
| Search & Navigation | Buscar texto en archivos seleccionados, excluir carpetas pesadas, cancelar y limitar resultados | Indexación distribuida |
| Terminal | Sesiones manuales, salida, cierre y aviso de permisos | Ejecución automática de tareas al iniciar |
| Git | Consultas de estado/diff/historial; add/commit confirmados | Push/pull/merge automáticos |
| Build | Java/Maven como flujo prioritario, salida, cancelación segura y código de salida | Build remoto |
| Debugger | Depuración Java inicial con requisitos visibles | Depuradores universales |
| Testing | Ejecutar pruebas Maven manualmente y mostrar resultado | Ejecución automática en segundo plano |
| Code Quality | Detectar herramientas y reportar disponibilidad; análisis solo al ser implementado y confirmado | Correcciones automáticas masivas |
| Environment | Detectar herramientas y mostrar versiones bajo demanda | Instalar o cambiar PATH automáticamente |
| Dependency | Leer manifiestos y mostrar dependencias declaradas | Instalar/actualizar sin consentimiento |
| Database | Detectar archivos y mostrar metadatos seguros | SQL automático o migraciones |
| Documentation / API | Abrir y localizar documentación/especificaciones | Publicar documentación automáticamente |
| Backup | Crear ZIP fuera del proyecto y verificar integridad | Restaurar sobrescribiendo sin revisión |

## 6. Rendimiento y límites iniciales

Los siguientes son objetivos de diseño, no mediciones ya realizadas:

- Inicio sin escanear recursivamente todo el disco ni ejecutar herramientas externas.
- Cargar módulos bajo demanda cuando sea posible.
- Mantener búsquedas acotadas por proyecto, con exclusiones configurables y cancelación.
- No cargar archivos grandes completos en el editor; establecer un límite configurable y ofrecer modo de solo lectura para archivos que lo superen.
- Evitar polling frecuente; preferir eventos y acciones explícitas.
- Evitar mantener procesos externos inactivos.
- Probar consumo en equipos modestos antes de declarar compatibilidad.

## 7. Seguridad y privacidad

- No enviar código, rutas ni métricas a servicios externos por defecto.
- Cloud, sync y colaboración permanecen desactivados/no conectados hasta que exista diseño de permisos y consentimiento.
- Validar rutas para evitar salir accidentalmente de la carpeta de proyecto en operaciones restringidas.
- No seguir enlaces simbólicos de forma recursiva sin política explícita.
- No borrar, sobrescribir, instalar, publicar, sincronizar ni ejecutar SQL sin confirmación específica.
- Los procesos externos deben mostrar comando, directorio de trabajo y propósito antes de ejecutarse cuando puedan modificar el proyecto.
- Los logs deben evitar secretos y contenido privado del código cuando no sea necesario.

## 8. Orden de implementación recomendado

1. Auditar el código actual y registrar qué existe, qué funciona y qué está incompleto. No modificar durante esta auditoría.
2. Corregir errores de compilación y pruebas existentes, uno por uno, con evidencia.
3. Consolidar contratos del Core: módulos, eventos, tareas, configuración y logging.
4. Integrar Workspace, navegación y preferencias sin añadir escaneos automáticos.
5. Consolidar Project Manager y Code Editor.
6. Completar Search & Navigation y notificaciones de tareas.
7. Estabilizar Terminal y Git con confirmaciones explícitas.
8. Completar Build, Testing y Debugger para Java/Maven.
9. Completar Environment y Code Quality inicial.
10. Documentar limitaciones, pruebas y criterios de salida de la versión 1.0.

No avanzar al siguiente bloque si el anterior no compila, sus pruebas no pasan o su documentación no refleja el comportamiento real.

## 9. Evidencia exigida por cada entrega

Cada módulo entregado debe incluir:

- Archivos agregados/modificados y motivo.
- Funciones implementadas y limitaciones conocidas.
- Pruebas agregadas y resultado real de su ejecución.
- Riesgos de compatibilidad y dependencias nuevas.
- Confirmación de que no se ejecutaron acciones fuera del alcance autorizado.
- Pasos manuales para verificar la función.

No se acepta “terminado” basado solamente en que existe una ventana, un botón, una clase vacía o un detector de herramientas.
