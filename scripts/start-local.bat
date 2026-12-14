@echo off
REM =====================================================================
REM  start-local.bat - Doble clic para levantar todo el sistema (Windows)
REM  Delega en start-local.ps1, que hace las verificaciones y el arranque.
REM =====================================================================
setlocal
title Microservicios Banco - Inicio local
cd /d "%~dp0"

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-local.ps1"
set "EXIT_CODE=%ERRORLEVEL%"

echo.
if "%EXIT_CODE%"=="0" (
    echo Listo. Puede cerrar esta ventana; los contenedores siguen ejecutandose en Docker.
) else (
    echo El inicio no se completo. Revise los mensajes anteriores.
)
pause
exit /b %EXIT_CODE%
