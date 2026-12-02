@echo off
chcp 65001 > nul
echo ========================================================
echo   Compilando Patrones Estructurales y Comportamentales con FlatLaf...
echo ========================================================

cd /d "%~dp0"
if not exist bin mkdir bin

javac -encoding UTF-8 -cp "lib/flatlaf-3.5.4.jar;src" -d bin -sourcepath src src/modelo/estados/*.java src/modelo/*.java src/datos/*.java src/logica/comandos/*.java src/logica/*.java src/presentacion/reportes/*.java src/presentacion/*.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] La compilación falló.
    pause
    exit /b %ERRORLEVEL%
)

echo [OK] Compilación exitosa.
echo Iniciando Interfaz Gráfica Moderna (FlatLaf Dark/Light)...
java -cp "bin;lib/flatlaf-3.5.4.jar" presentacion.AppGUI
