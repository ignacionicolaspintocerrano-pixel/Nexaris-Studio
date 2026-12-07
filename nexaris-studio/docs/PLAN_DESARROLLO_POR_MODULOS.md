# Nexaris Studio — Plan de desarrollo por módulos

Empresa: Nexaries Technologies  
Producto: Nexaris Studio  
Objetivo inicial: versión 1.0 para Windows, con consumo moderado de recursos.

Este documento organiza el trabajo posterior a la auditoría. No afirma que las funciones estén implementadas: define el orden, los límites y las condiciones para aceptarlas.

## 1. Principios de desarrollo

1. El Core debe permanecer pequeño, estable y sin dependencias de módulos opcionales.
2. Ningún módulo debe bloquear el hilo de interfaz Swing (EDT).
3. Las tareas largas se ejecutan en segundo plano y permiten cancelar cuando sea seguro.
4. Los módulos se comunican mediante interfaces y eventos; no deben acceder directamente a las clases internas de otros módulos.
5. La configuración debe tener valores predeterminados seguros y validación al cargar.
6. No ejecutar procesos, scripts, compilaciones, pruebas, comandos Git modificadores ni operaciones sobre archivos sin una acción clara del usuario y confirmación cuando corresponda.
7. No instalar, actualizar, descargar o sincronizar herramientas automáticamente.
8. Una pantalla, botón o detector no equivale a una función terminada.

## 2. Orden de implementación recomendado

### Etapa 0 — Auditoría y estabilización
- Revisar estructura, dependencias, licencias y puntos de entrada.
- Identificar duplicados, código muerto y acoplamientos.
- Revisar pruebas existentes y documentar qué cubren, sin ejecutarlas durante la auditoría.
- Definir convenciones de paquetes, errores, logs y configuración.
- No borrar ni reescribir archivos hasta que la lista de cambios sea revisada y autorizada.

**Aceptación:** inventario de archivos y módulos, mapa de dependencias, riesgos y plan de cambios aprobado.

### Etapa 1 — Base de plataforma
Orden sugerido:
1. Application Launcher
2. Configuration Manager
3. Logging Manager
4. Security Manager
5. Event Manager
6. Communication Manager
7. Module Manager
8. Workspace & Window Manager
9. Theme & Appearance Manager
10. Notification & Event Center

**Aceptación:** inicio y cierre limpios, configuración validada, logs rotativos, eventos tipados, carga/descarga controlada de módulos y UI que no se congela.

### Etapa 2 — Experiencia principal de desarrollo
1. Project Manager
2. File & Resource Manager
3. Code Editor
4. Search & Navigation Manager
5. Code Intelligence Manager
6. Terminal Manager

**Aceptación:** abrir y crear proyectos, navegar archivos, editar y guardar, buscar texto, y terminal manual con cierre seguro de procesos. Las funciones avanzadas del editor se incorporan progresivamente.

### Etapa 3 — Ciclo de construcción y calidad
1. Environment Manager
2. Dependency Manager
3. Build & Release Manager
4. Testing Manager
5. Debugger Manager
6. Code Quality Manager
7. Git Manager

**Aceptación:** detectar herramientas sin instalarlas, mostrar comandos previstos antes de ejecutarlos, solicitar confirmación, capturar salida/errores, cancelar de forma segura y conservar el historial de tareas.

### Etapa 4 — Datos, documentación y recuperación
1. Backup & Recovery Manager
2. Database Manager
3. API Manager
4. Documentation & Knowledge Manager
5. Report Generator
6. Search & Index Service

**Aceptación:** backups verificables, restauración con vista previa y confirmación, conexiones de base de datos de solo lectura por defecto, documentación local y reportes exportables.

### Etapa 5 — Productividad
1. Workflow & Automation Manager
2. TaskFlow / Task Manager
3. Project Builder
4. Service Manager
5. Update Manager
6. Environment & Profile Manager
7. Performance & Resource Manager
8. Analytics & Insights Manager

**Aceptación:** automatizaciones desactivadas por defecto, vista previa de acciones, perfiles exportables, métricas locales opcionales y límites de recursos configurables.

### Etapa 6 — Ecosistema posterior a 1.0
1. Extension & Plugin Manager
2. Marketplace Manager
3. Localization Manager
4. Accessibility Manager
5. Help & Onboarding Center
6. Crash & Diagnostics Manager
7. Cloud & Sync Manager
8. Collaboration Manager
9. Remote Development Manager
10. UI Designer & Interface Builder

Estas funciones no deben retrasar una versión 1.0 local y estable. Marketplace, extensiones, nube y colaboración requieren un modelo de seguridad, autenticación, permisos y revisión adicional.

## 3. Contrato mínimo de cada módulo

Cada módulo debe documentar:
- Propósito y funciones incluidas.
- Funciones explícitamente fuera de alcance.
- Interfaz pública y eventos emitidos/consumidos.
- Configuración y valores predeterminados.
- Archivos que puede leer y escribir.
- Procesos externos que puede iniciar.
- Permisos y confirmaciones requeridos.
- Errores esperables y recuperación.
- Consumo aproximado de memoria/CPU y comportamiento en segundo plano.
- Pruebas unitarias e integración necesarias.
- Criterios de aceptación verificables.

## 4. Reglas de rendimiento para el equipo objetivo

El equipo de referencia tiene 4 GB de RAM, procesador de entrada y disco HDD. Por eso:
- Cargar módulos bajo demanda; no iniciar todos al arrancar.
- Evitar indexación completa automática. Ofrecer indexación manual o incremental y excluibles.
- Limitar tamaño de archivos editables en la primera versión y advertir antes de abrir archivos grandes.
- No mantener múltiples servidores, runtimes o procesos auxiliares activos sin necesidad.
- Usar paginación o carga progresiva en listas grandes.
- Evitar animaciones constantes y efectos visuales pesados.
- Permitir desactivar análisis, notificaciones y servicios no esenciales.
- Medir consumo real antes de fijar objetivos numéricos definitivos.

## 5. Seguridad y consentimiento

- Mostrar qué operación se realizará, sobre qué ruta/proyecto y con qué herramienta.
- Para sobrescribir, borrar, restaurar, instalar, actualizar, publicar, sincronizar o ejecutar scripts: confirmación explícita.
- No construir comandos concatenando texto sin validar argumentos y rutas.
- No guardar contraseñas ni tokens en texto plano.
- No enviar proyectos o telemetría a servicios externos por defecto.
- Las integraciones remotas deben estar desactivadas hasta que el usuario las configure.
- Los logs deben evitar contraseñas, tokens y contenido privado del código.

## 6. Plantilla de estado para cada sistema

Usar uno de estos estados:
- **Completo:** implementación funcional, pruebas relevantes y documentación.
- **Parcial:** existe funcionalidad real, pero faltan capacidades o pruebas.
- **Prototipo:** estructura o demostración limitada, no apta para considerarse funcional.
- **Pendiente:** no existe implementación comprobable.
- **Bloqueado:** depende de una decisión, herramienta o módulo aún no disponible.

No cambiar el estado a Completo solo porque el proyecto compile o exista una ventana.

## 7. Flujo de trabajo por entrega

1. Revisar el estado real y el alcance del módulo.
2. Proponer archivos nuevos/modificados y explicar riesgos.
3. Esperar autorización del usuario.
4. Implementar únicamente el alcance aprobado.
5. Informar exactamente qué cambió.
6. Proponer comandos de compilación/pruebas, pero no ejecutarlos sin autorización.
7. Comparar resultados con criterios de aceptación.
8. Actualizar documentación y matriz de estado.

## 8. Primera tarea tras la auditoría

Corregir primero los problemas del Core y de la arquitectura detectados por la auditoría. No comenzar por módulos llamativos como Marketplace, Cloud, Collaboration o UI Designer. La estabilidad del núcleo tiene prioridad.
