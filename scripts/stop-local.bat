@echo off
REM =====================================================================
REM  stop-local.bat - Doble clic para detener el sistema y eliminar
REM  contenedores, datos e imagenes del proyecto (Windows).
REM  Delega en stop-local.ps1.
REM =====================================================================
setlocal
title Microservicios Banco - Detener entorno local
cd /d "%~dp0"

powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0stop-local.ps1"
set "EXIT_CODE=%ERRORLEVEL%"

echo.
pause
exit /b %EXIT_CODE%
