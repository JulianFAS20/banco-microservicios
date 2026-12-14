#!/usr/bin/env bash
# =====================================================================
#  stop-local.command - Doble clic en macOS para detener el sistema y
#  limpiar el entorno. Delega en stop-local.sh.
# =====================================================================
cd "$(dirname "$0")"
bash ./stop-local.sh
codigo=$?
echo
read -r -n 1 -s -p "Presione cualquier tecla para cerrar esta ventana..."
echo
exit $codigo
