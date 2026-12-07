# Nexaris Studio — Contrato técnico de módulos

## Objetivo

Establecer reglas comunes para que los 47 sistemas puedan evolucionar sin acoplarse entre sí ni volver pesado el núcleo.

## 1. Estructura lógica

- **Core:** ciclo de vida, configuración, logging, eventos, seguridad y registro de módulos.
- **UI:** ventanas, paneles, acciones y presentación Swing. La UI no contiene lógica de negocio pesada.
- **Módulos:** capacidades independientes registradas en el Core.
- **Adaptadores:** comunicación con herramientas externas (Maven, Gradle, Git, CMake, JDK y otras).
- **Persistencia:** preferencias y datos locales con formatos/versiones documentados.

La estructura física de paquetes debe confirmarse después de la auditoría; no reorganizar todo el repositorio de forma preventiva.

## 2. Ciclo de vida esperado

Cada módulo declara un identificador estable, versión, descripción, dependencias obligatorias/opcionales y capacidades. El Module Manager debe poder validar dependencias antes de activarlo. La inicialización debe ser explícita y no ejecutar tareas externas por sorpresa.

Estados conceptuales: DESCUBIERTO, DISPONIBLE, INICIALIZANDO, ACTIVO, DETENIENDO, DETENIDO y ERROR. Las transiciones inválidas deben rechazarse y registrarse.

## 3. Comunicación

- Preferir interfaces pequeñas y eventos tipados.
- Evitar referencias globales al objeto principal de la aplicación.
- No permitir que un módulo modifique directamente el estado interno de otro.
- Los eventos deben transportar datos mínimos, sin secretos.
- Las tareas largas deben informar progreso y resultado sin bloquear Swing EDT.

## 4. Operaciones externas

Todo adaptador de procesos debe:
- Recibir ejecutable y argumentos como elementos separados, no como una cadena de shell construida con entradas sin validar.
- Mostrar herramienta, argumentos relevantes, directorio de trabajo y efectos esperados antes de iniciar.
- Capturar salida estándar y errores sin bloquear.
- Aplicar límites de tiempo cuando corresponda.
- Permitir cancelación y cerrar procesos hijos de forma controlada.
- No ejecutar procesos durante el arranque salvo necesidad documentada y autorizada.

## 5. Persistencia y archivos

- Configuración con versión de esquema y validación.
- Escrituras importantes mediante archivo temporal y reemplazo seguro cuando sea posible.
- Backups antes de migraciones o cambios masivos.
- No modificar archivos externos al workspace sin explicar el motivo y pedir confirmación.
- Nunca asumir que una ruta es segura solo porque está dentro de una carpeta seleccionada.

## 6. Interfaz Swing

- Todas las actualizaciones de componentes Swing en el EDT.
- Operaciones de disco, red, procesos y análisis en segundo plano.
- Ventanas y paneles deben liberar listeners y recursos al cerrarse.
- Accesos por teclado deben tener alternativas visibles en menús.
- La interfaz debe seguir siendo usable con escalado de Windows y resoluciones modestas.

## 7. Pruebas mínimas

- Unitarias para validadores, estados, configuración y lógica independiente de UI.
- Integración para carga/descarga de módulos y comunicación entre componentes.
- Pruebas de errores: dependencia ausente, archivo inválido, proceso que falla, timeout y cancelación.
- Pruebas de interfaz para flujos principales cuando sea viable.
- Ninguna prueba debe depender de servicios externos o modificar datos reales del usuario.

## 8. Definición de terminado

Un módulo solo se considera **Completo** cuando:
1. Su alcance está documentado.
2. Sus funciones principales trabajan realmente.
3. Sus errores se manejan sin cerrar toda la aplicación.
4. Respeta el contrato de seguridad y rendimiento.
5. Tiene pruebas relevantes y documentación de uso.
6. Se verificó su integración con el Core.
7. Las limitaciones restantes están declaradas.
