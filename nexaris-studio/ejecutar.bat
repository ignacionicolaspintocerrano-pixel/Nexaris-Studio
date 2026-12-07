@echo off
rem Nexaris Studio 1.0.0 - abrir la aplicacion ya compilada
cd /d "%~dp0"

if not exist "target\nexaris-studio.jar" (
    echo No se encontro target\nexaris-studio.jar.
    echo Ejecuta compilar.bat y confirma que Maven termine correctamente.
    pause
    exit /b 1
)

java -jar "target\nexaris-studio.jar"
if errorlevel 1 (
    echo.
    echo Nexaris Studio se cerro con un error.
    pause
    exit /b 1
)
