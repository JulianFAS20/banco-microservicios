# =====================================================================
#  stop-local.ps1 - Detiene el sistema y elimina contenedores, red,
#  volumen de datos e imagenes construidas del proyecto (Windows)
#  Uso: doble clic en scripts\stop-local.bat, o bien:  .\scripts\stop-local.ps1
# =====================================================================

$ErrorActionPreference = 'Continue'
Set-Location -Path (Join-Path $PSScriptRoot "..")

function Write-Paso([string]$mensaje) { Write-Host "`n==> $mensaje" -ForegroundColor Cyan }
function Write-Ok([string]$mensaje) { Write-Host "    [OK] $mensaje" -ForegroundColor Green }
function Write-Fallo([string]$mensaje) { Write-Host "    [ERROR] $mensaje" -ForegroundColor Red }

Write-Host ""
Write-Host "=================================================================" -ForegroundColor Yellow
Write-Host "   Microservicios Banco - Detener y limpiar entorno local" -ForegroundColor Yellow
Write-Host "=================================================================" -ForegroundColor Yellow

Write-Paso "Verificando Docker"
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Fallo "Docker no esta instalado."
    exit 1
}
docker info *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Fallo "El motor de Docker no esta en ejecucion; no hay contenedores que detener."
    exit 1
}
Write-Ok "Motor de Docker disponible"

# --rmi local : elimina las imagenes construidas por este proyecto (clientes-service y cuentas-service)
# -v          : elimina el volumen de datos de PostgreSQL (el siguiente inicio parte de una base limpia)
# --remove-orphans : elimina contenedores huerfanos del proyecto
Write-Paso "Deteniendo contenedores y eliminando red, volumenes e imagenes del proyecto"
docker compose down --rmi local -v --remove-orphans
if ($LASTEXITCODE -ne 0) {
    Write-Fallo "docker compose down fallo. Revise el mensaje anterior."
    exit 1
}

Write-Host ""
Write-Host "=================================================================" -ForegroundColor Green
Write-Host "   Entorno detenido y limpio" -ForegroundColor Green
Write-Host "=================================================================" -ForegroundColor Green
Write-Host "   Eliminado: contenedores, red, volumen de datos e imagenes de los microservicios."
Write-Host "   Se conservan las imagenes base (postgres, rabbitmq) para acelerar el proximo inicio."
Write-Host "   Para volver a levantar el sistema: scripts\start-local.bat"
Write-Host ""
exit 0
