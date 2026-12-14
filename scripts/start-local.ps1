# =====================================================================
#  start-local.ps1 - Levanta todo el sistema en Docker (Windows)
#  Uso: doble clic en scripts\start-local.bat, o bien:  .\scripts\start-local.ps1
# =====================================================================

$ErrorActionPreference = 'Continue'
Set-Location -Path (Join-Path $PSScriptRoot "..")

$Servicios = @('postgres', 'rabbitmq', 'clientes-service', 'cuentas-service')
$TimeoutDockerSeg = 120
$TimeoutServiciosSeg = 300

function Write-Paso([string]$mensaje) { Write-Host "`n==> $mensaje" -ForegroundColor Cyan }
function Write-Ok([string]$mensaje) { Write-Host "    [OK] $mensaje" -ForegroundColor Green }
function Write-Fallo([string]$mensaje) { Write-Host "    [ERROR] $mensaje" -ForegroundColor Red }

Write-Host ""
Write-Host "=================================================================" -ForegroundColor Yellow
Write-Host "   Microservicios Banco - Clientes y Cuentas (inicio local)" -ForegroundColor Yellow
Write-Host "=================================================================" -ForegroundColor Yellow

# 1. Docker instalado
Write-Paso "Verificando que Docker este instalado"
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Fallo "Docker no esta instalado. Descarguelo desde https://www.docker.com/products/docker-desktop/"
    exit 1
}
Write-Ok (docker --version)

# 2. Motor de Docker en ejecucion (si no lo esta, se intenta abrir Docker Desktop)
Write-Paso "Verificando que el motor de Docker este en ejecucion"
docker info *> $null
if ($LASTEXITCODE -ne 0) {
    $dockerDesktop = Join-Path $env:ProgramFiles 'Docker\Docker\Docker Desktop.exe'
    if (Test-Path $dockerDesktop) {
        Write-Host "    Docker Desktop no esta iniciado. Abriendolo..."
        Start-Process -FilePath $dockerDesktop
    } else {
        Write-Fallo "El motor de Docker no responde. Inicie Docker Desktop y vuelva a intentarlo."
        exit 1
    }
    $inicio = Get-Date
    do {
        Start-Sleep -Seconds 3
        docker info *> $null
        $transcurrido = ((Get-Date) - $inicio).TotalSeconds
    } while ($LASTEXITCODE -ne 0 -and $transcurrido -lt $TimeoutDockerSeg)
    if ($LASTEXITCODE -ne 0) {
        Write-Fallo "Docker no estuvo listo despues de $TimeoutDockerSeg segundos."
        exit 1
    }
}
Write-Ok "Motor de Docker disponible"

# 3. Docker Compose v2
docker compose version *> $null
if ($LASTEXITCODE -ne 0) {
    Write-Fallo "No se encontro 'docker compose' (v2). Actualice Docker Desktop."
    exit 1
}

# 4. Construir imagenes y levantar contenedores
Write-Paso "Construyendo imagenes y levantando contenedores (la primera vez puede tardar varios minutos)"
docker compose up -d --build
if ($LASTEXITCODE -ne 0) {
    Write-Fallo "docker compose up fallo. Revise el mensaje anterior (por ejemplo, puertos ocupados)."
    exit 1
}

# 5. Esperar a que todos los servicios esten saludables
Write-Paso "Esperando a que los servicios esten saludables"
$inicio = Get-Date
do {
    Start-Sleep -Seconds 3
    $estados = @{}
    foreach ($s in $Servicios) {
        $estado = docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' $s 2>$null
        $estados[$s] = if ($estado) { $estado.Trim() } else { 'sin-iniciar' }
    }
    $pendientes = @($Servicios | Where-Object { $estados[$_] -ne 'healthy' })
    $resumen = ($Servicios | ForEach-Object { "$_=$($estados[$_])" }) -join '  '
    Write-Host "    $resumen"
    $transcurrido = ((Get-Date) - $inicio).TotalSeconds
} while ($pendientes.Count -gt 0 -and $transcurrido -lt $TimeoutServiciosSeg)

if ($pendientes.Count -gt 0) {
    Write-Fallo "Servicios no saludables: $($pendientes -join ', '). Revise los logs con: docker compose logs"
    exit 1
}

# 6. Resumen
Write-Host ""
Write-Host "=================================================================" -ForegroundColor Green
Write-Host "   Sistema en ejecucion" -ForegroundColor Green
Write-Host "=================================================================" -ForegroundColor Green
Write-Host "   API Clientes ........ http://localhost:8081/api/clientes"
Write-Host "   API Cuentas ......... http://localhost:8082/api/cuentas"
Write-Host "   API Movimientos ..... http://localhost:8082/api/movimientos"
Write-Host "   API Reportes ........ http://localhost:8082/api/reportes?fecha=AAAA-MM-DD,AAAA-MM-DD&cliente={clienteId}"
Write-Host "   Consola RabbitMQ .... http://localhost:15672  (guest / guest)"
Write-Host "   PostgreSQL .......... localhost:5432  (postgres / postgres)"
Write-Host ""
Write-Host "   Coleccion Postman ... postman\Microservicios-Banco.postman_collection.json"
Write-Host "   Ver logs ............ docker compose logs -f"
Write-Host "   Detener ............. docker compose down      (agregue -v para borrar los datos)"
Write-Host ""
exit 0
