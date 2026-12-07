# Instrucción para Claude — Auditoría inicial de Nexaris Studio

Lee primero `README.md`, `docs/PLAN_MAESTRO_NEXARIS_STUDIO.md`, `docs/ESPECIFICACION_TECNICA_FASE_1.md` y `docs/MATRIZ_DE_IMPLEMENTACION.md`.

## Objetivo de esta primera tarea

Realizar una auditoría técnica del repositorio y preparar un plan de trabajo verificable. **En esta etapa no debes modificar archivos ni ejecutar acciones que cambien el proyecto.**

## Restricciones

1. No editar, crear, borrar, mover ni renombrar archivos.
2. No instalar ni actualizar dependencias.
3. No ejecutar scripts del proyecto, compilaciones, pruebas, comandos de build ni aplicaciones.
4. No ejecutar SQL ni modificar bases de datos, configuraciones o variables del sistema.
5. No ejecutar `git add`, `commit`, `push`, `pull`, `merge`, `reset`, `checkout`, `clean` ni otros comandos que cambien el repositorio.
6. Puedes inspeccionar archivos y estructura. Si necesitas comandos Git, solicita al usuario que los proporcione; no los inventes ni los ejecutes por tu cuenta.
7. No asumas que una pantalla o clase significa que el sistema está terminado.

## Entregables

A. Resumen de arquitectura actual y dependencias.  
B. Inventario de los 47 sistemas, con estado real: implementado, parcial, pendiente o futuro.  
C. Lista de errores potenciales encontrados, con archivo y evidencia.  
D. Dependencias circulares, acoplamientos y riesgos de rendimiento.  
E. Matriz de pruebas existentes y pruebas que faltan.  
F. Plan de trabajo ordenado en bloques pequeños, indicando archivos que probablemente habría que tocar y por qué.  
G. Riesgos y compatibilidad con Windows y equipos de recursos modestos.

## Formato de respuesta

Por cada sistema indica: estado, evidencia concreta (clases/archivos), limitaciones y siguiente paso. Separa claramente hechos observados de hipótesis. No declares compilación ni pruebas exitosas porque no debes ejecutarlas en esta etapa.

Al terminar, detente y espera instrucciones. El usuario decidirá qué bloque autorizar y qué comandos Git proporcionar. No continúes automáticamente con cambios.
