@echo off
setlocal
title Nexaris Studio - Compilar
cd /d "%~dp0"

set "MVN=%USERPROFILE%\OneDrive\Documents\apache-maven-3.10.2-bin\apache-maven-3.10.2\bin\mvn.cmd"

if not exist "%MVN%" (
    echo ERROR: No se encontro Maven.
    echo Ruta: "%MVN%"
    pause
    exit /b 1
)

if not exist "pom.xml" (
    echo ERROR: No se encontro pom.xml.
    pause
    exit /b 1
)

call "%MVN%" clean verify
echo.
pause
endlocal