# Nexaris Studio 1.0.0 — Notas de versión

**Empresa:** Nexaries Technologies  
**Lema:** Una aplicación. Todo integrado.  
**Plataforma:** Windows primero; Java 17 o superior.

## Incluido
- Ventana Swing principal con tema FlatLaf.
- Gestión inicial de proyectos, editor de texto, terminal y búsqueda local.
- Herramientas iniciales de Git, build, pruebas, depuración, calidad, entorno y backup.
- Menú de módulos adicionales reorganizado por área.
- Marketplace local con búsqueda de fichas de ejemplo.
- Collaboration local con participantes de sesión y notas en memoria.
- Remote Development con validación local de perfiles SSH/SFTP.
- Cloud & Sync con vista previa local y exclusión de archivos habituales de secretos.
- Diagnósticos de fallos con exportación manual.

## Límites conocidos
- La compilación Maven y JUnit no están certificadas en este paquete.
- Marketplace no descarga ni instala extensiones.
- Cloud & Sync no se conecta a proveedores ni transfiere archivos.
- Collaboration no dispone de cuentas, servidor ni sincronización.
- Remote Development no abre conexiones SSH/SFTP ni almacena credenciales.
- Los módulos descritos como parciales en la matriz no deben considerarse completos para producción.
- No se incluye un JAR final compilado.

## Requisitos
- Windows 10/11 recomendado.
- Java 17 o superior.
- Apache Maven 3.10.2.
- Internet durante la primera compilación para descargar dependencias Maven.

## Compilar y ejecutar
1. Descomprimir el ZIP.
2. Tener Maven en PATH, en `MAVEN_HOME` o en una carpeta hermana llamada `apache-maven-3.10.2`.
3. Ejecutar `compilar.bat` y esperar `BUILD SUCCESS`.
4. Ejecutar `ejecutar.bat`.

No ejecutar la aplicación si la compilación o las pruebas fallan.
