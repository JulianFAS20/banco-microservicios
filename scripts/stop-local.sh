#!/usr/bin/env bash
# =====================================================================
#  stop-local.sh - Detiene el sistema y elimina contenedores, red,
#  volumen de datos e imagenes construidas del proyecto (macOS / Linux)
#  Uso: ./scripts/stop-local.sh   (en macOS tambien: doble clic en scripts/stop-local.command)
# =====================================================================
set -uo pipefail
cd "$(dirname "$0")/.."

paso()  { printf '\n\033[36m==> %s\033[0m\n' "$1"; }
ok()    { printf '    \033[32m[OK]\033[0m %s\n' "$1"; }
fallo() { printf '    \033[31m[ERROR]\033[0m %s\n' "$1"; }

printf '\n\033[33m=================================================================\n'
printf '   Microservicios Banco - Detener y limpiar entorno local\n'
printf '=================================================================\033[0m\n'

paso "Verificando Docker"
if ! command -v docker >/dev/null 2>&1; then
    fallo "Docker no esta instalado."
    exit 1
fi
if ! docker info >/dev/null 2>&1; then
    fallo "El motor de Docker no esta en ejecucion; no hay contenedores que detener."
    exit 1
fi
ok "Motor de Docker disponible"

# --rmi local : elimina las imagenes construidas por este proyecto (clientes-service y cuentas-service)
# -v          : elimina el volumen de datos de PostgreSQL (el siguiente inicio parte de una base limpia)
# --remove-orphans : elimina contenedores huerfanos del proyecto
paso "Deteniendo contenedores y eliminando red, volumenes e imagenes del proyecto"
if ! docker compose down --rmi local -v --remove-orphans; then
    fallo "docker compose down fallo. Revise el mensaje anterior."
    exit 1
fi

printf '\n\033[32m=================================================================\n'
printf '   Entorno detenido y limpio\n'
printf '=================================================================\033[0m\n'
cat <<'EOF'
   Eliminado: contenedores, red, volumen de datos e imagenes de los microservicios.
   Se conservan las imagenes base (postgres, rabbitmq) para acelerar el proximo inicio.
   Para volver a levantar el sistema: ./scripts/start-local.sh

EOF
exit 0
