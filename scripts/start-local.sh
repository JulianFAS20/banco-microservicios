#!/usr/bin/env bash
# =====================================================================
#  start-local.sh - Levanta todo el sistema en Docker (macOS / Linux)
#  Uso: ./scripts/start-local.sh   (en macOS tambien: doble clic en scripts/start-local.command)
# =====================================================================
set -uo pipefail
cd "$(dirname "$0")/.."

SERVICIOS=(postgres rabbitmq clientes-service cuentas-service)
TIMEOUT_DOCKER=120
TIMEOUT_SERVICIOS=300

paso()  { printf '\n\033[36m==> %s\033[0m\n' "$1"; }
ok()    { printf '    \033[32m[OK]\033[0m %s\n' "$1"; }
fallo() { printf '    \033[31m[ERROR]\033[0m %s\n' "$1"; }

printf '\n\033[33m=================================================================\n'
printf '   Microservicios Banco - Clientes y Cuentas (inicio local)\n'
printf '=================================================================\033[0m\n'

# 1. Docker instalado
paso "Verificando que Docker este instalado"
if ! command -v docker >/dev/null 2>&1; then
    fallo "Docker no esta instalado. Descarguelo desde https://www.docker.com/products/docker-desktop/"
    exit 1
fi
ok "$(docker --version)"

# 2. Motor de Docker en ejecucion (en macOS se intenta abrir Docker Desktop)
paso "Verificando que el motor de Docker este en ejecucion"
if ! docker info >/dev/null 2>&1; then
    if [[ "$(uname)" == "Darwin" ]]; then
        echo "    Docker Desktop no esta iniciado. Abriendolo..."
        open -a Docker || true
    else
        fallo "El motor de Docker no responde. Inicielo (p. ej. 'sudo systemctl start docker') y reintente."
        exit 1
    fi
    inicio=$SECONDS
    until docker info >/dev/null 2>&1; do
        if (( SECONDS - inicio >= TIMEOUT_DOCKER )); then
            fallo "Docker no estuvo listo despues de ${TIMEOUT_DOCKER} segundos."
            exit 1
        fi
        sleep 3
    done
fi
ok "Motor de Docker disponible"

# 3. Docker Compose v2
if ! docker compose version >/dev/null 2>&1; then
    fallo "No se encontro 'docker compose' (v2). Actualice Docker."
    exit 1
fi

# 4. Construir imagenes y levantar contenedores
paso "Construyendo imagenes y levantando contenedores (la primera vez puede tardar varios minutos)"
if ! docker compose up -d --build; then
    fallo "docker compose up fallo. Revise el mensaje anterior (por ejemplo, puertos ocupados)."
    exit 1
fi

# 5. Esperar a que todos los servicios esten saludables
paso "Esperando a que los servicios esten saludables"
inicio=$SECONDS
while true; do
    sleep 3
    pendientes=()
    resumen=""
    for s in "${SERVICIOS[@]}"; do
        estado=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' "$s" 2>/dev/null || echo "sin-iniciar")
        resumen+="$s=$estado  "
        [[ "$estado" == "healthy" ]] || pendientes+=("$s")
    done
    echo "    $resumen"
    (( ${#pendientes[@]} == 0 )) && break
    if (( SECONDS - inicio >= TIMEOUT_SERVICIOS )); then
        fallo "Servicios no saludables: ${pendientes[*]}. Revise los logs con: docker compose logs"
        exit 1
    fi
done

# 6. Resumen
printf '\n\033[32m=================================================================\n'
printf '   Sistema en ejecucion\n'
printf '=================================================================\033[0m\n'
cat <<'EOF'
   API Clientes ........ http://localhost:8081/api/clientes
   API Cuentas ......... http://localhost:8082/api/cuentas
   API Movimientos ..... http://localhost:8082/api/movimientos
   API Reportes ........ http://localhost:8082/api/reportes?fecha=AAAA-MM-DD,AAAA-MM-DD&cliente={clienteId}
   Consola RabbitMQ .... http://localhost:15672  (guest / guest)
   PostgreSQL .......... localhost:5432  (postgres / postgres)

   Coleccion Postman ... postman/Microservicios-Banco.postman_collection.json
   Ver logs ............ docker compose logs -f
   Detener ............. docker compose down      (agregue -v para borrar los datos)

EOF
exit 0
