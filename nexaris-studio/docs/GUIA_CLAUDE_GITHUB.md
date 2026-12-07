# Guía de trabajo para Claude y GitHub

## Antes de tocar el código
1. Confirma la rama y el estado del repositorio con comandos de solo lectura.
2. Inspecciona README, `pom.xml`, `src/main`, `src/test` y documentación.
3. Compara el código real con `PLAN_MAESTRO_NEXARIS_STUDIO.md`.
4. Entrega una auditoría y un plan; espera aprobación.

## Reglas de trabajo
- No crear un segundo proyecto ni reemplazar el repositorio.
- No borrar archivos por considerarlos innecesarios: primero listar y explicar.
- No modificar archivos externos al repositorio.
- No instalar software en el equipo.
- No hacer push, reset, clean, checkout destructivo, rebase ni force push sin autorización expresa.
- No ejecutar comandos que cambien archivos antes de presentar el comando exacto y su efecto.
- Trabajar en cambios pequeños y revisables.
- Antes de cada etapa, enumerar archivos que se crearán/modificarán.
- Después de cada etapa, informar archivos tocados, comportamiento implementado, limitaciones y pruebas realizadas.
- No afirmar que se compiló o probó si no se ejecutó realmente.

## Comandos Git que el usuario puede indicar
Estos son ejemplos para que el usuario decida cuándo ejecutarlos; Claude no debe ejecutarlos por su cuenta:

```bash
git status --short
git branch --show-current
git log -5 --oneline
```

Para preparar y revisar un commit, el usuario puede pedir primero una propuesta de:

```bash
git diff --check
git status --short
git diff --stat
```

Solo después de revisar los cambios y autorizarlo, el usuario decidirá si usa `git add`, `git commit` y `git push`.

## Entrega esperada de la auditoría
- Matriz de módulos con estados: No iniciado / Diseño / Prototipo / Implementación / Integrado / Probado / Completo.
- Evidencia concreta para cada estado.
- Riesgos de compatibilidad y rendimiento.
- Dependencias propuestas y justificación.
- Plan por etapas y criterios de aceptación.
