# Nexaris Studio — Entrega de módulos 39–46

## Implementado

| Módulo | Servicio incorporado | Alcance de esta entrega |
|---|---|---|
| 39 Extension & Plugin Manager | `ExtensionManager` | Inspecciona ZIP/JAR/VSIX/NexPlugin, detecta manifiestos sin extraer ni ejecutar paquetes. |
| 40 Marketplace Manager | `MarketplaceCatalog` | Catálogo local de ejemplo, búsqueda y categorías; no descarga ni instala. |
| 41 Cloud & Sync Manager | `CloudSyncManager` | Vista previa de archivos candidatos; excluye secretos `.env*`, enlaces simbólicos y carpetas generadas. No conecta ni transfiere. |
| 42 Collaboration Manager | `CollaborationManager` | Modelo local de participantes, roles y notas en memoria; sin servidor ni transmisión. |
| 43 Remote Development Manager | `RemoteDevelopmentManager` | Validación de perfiles SSH/SFTP en memoria; sin credenciales ni conexiones. |
| 44 Localization Manager | `LocalizationManager` | Diccionario base ES/EN y selección de Locale; no traduce aún toda la interfaz. |
| 45 Accessibility Manager | `AccessibilityManager` | API Swing para escala de texto y alto contraste; falta auditoría completa y controles globales. |
| 46 Help & Onboarding Center | `HelpCenter` | Seis temas de ayuda y búsqueda por texto/categoría; falta onboarding interactivo persistente. |

Los ocho módulos aparecen como entradas en Herramientas y generan un informe desde el proyecto abierto. Se añadieron nueve pruebas JUnit para los servicios y las correcciones de seguridad/restauración.

## Revisión correctiva

- Se corrigió la restauración del alto contraste: ya no se insertan valores `null` en `UIDefaults` y se recuperan los valores previos.
- La escala de texto se calcula desde las fuentes originales, por lo que aplicar varias escalas no acumula cambios.
- Los analizadores generales omiten archivos simbólicos para no salir del proyecto seleccionado.
- Cloud & Sync ahora recorre archivos en streaming, limita memoria y excluye rutas de salida sin distinguir mayúsculas/minúsculas, además de nombres habituales de claves y credenciales.
- Remote Development rechaza espacios y caracteres de control en el host.
- Se añadieron pruebas para restauración de apariencia, entradas remotas inválidas y exclusiones sensibles.

## Verificación

- Inspección estática de fuentes y configuración: realizada.
- Integridad del ZIP: comprobada.
- Compilación Java, Maven y JUnit: no ejecutados en esta revisión; requieren autorización explícita del usuario.


## Limitaciones

Esta es una base funcional integrada, no una entrega de producción. Marketplace, Cloud, Collaboration y Remote Development no tienen servicios externos. Localization, Accessibility y Help necesitan integración más profunda en toda la interfaz. La auditoría completa sigue reservada para el final del desarrollo.
