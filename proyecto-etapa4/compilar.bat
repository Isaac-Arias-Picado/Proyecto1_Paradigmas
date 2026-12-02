@echo off
rem Compila la etapa 4 y genera cemestre.jar en esta misma carpeta.
rem Uso: compilar.bat   (desde cualquier carpeta)
rem Despues: java -jar cemestre.jar

setlocal enabledelayedexpansion
cd /d "%~dp0"

if exist build rmdir /s /q build
mkdir build

rem Lista de fuentes con rutas relativas, para evitar problemas con espacios
if exist fuentes.txt del fuentes.txt
for /r src %%f in (*.java) do (
    set "ruta=%%f"
    echo !ruta:%CD%\=!>> fuentes.txt
)

javac -encoding UTF-8 -cp lib\gson-2.15.0.jar -d build @fuentes.txt
if errorlevel 1 (
    echo Error de compilacion.
    del fuentes.txt
    exit /b 1
)
del fuentes.txt

rem Archivos que no son codigo (iconos) se copian para que entren al jar
if exist src\resources xcopy /e /i /q /y src\resources build\resources >nul

jar cfm cemestre.jar MANIFEST.MF -C build .
if errorlevel 1 (
    echo Error al generar el jar.
    exit /b 1
)

echo Listo. Ejecute: java -jar cemestre.jar
