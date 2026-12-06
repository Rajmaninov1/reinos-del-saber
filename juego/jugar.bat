@echo off
rem Inicia Reinos del Saber. Requiere Java 21 o superior.
cd /d "%~dp0"
java -jar reinos-del-saber.jar
if errorlevel 1 (
  echo.
  echo No se pudo iniciar el juego. Comprueba que Java 21 o superior este instalado con: java -version
  pause
)
