#!/usr/bin/env bash
# =====================================================================
#  start-local.command - Doble clic en macOS para levantar el sistema.
#  Finder abre los archivos .command en la Terminal; delega en start-local.sh.
# =====================================================================
cd "$(dirname "$0")"
bash ./start-local.sh
codigo=$?
echo
read -r -n 1 -s -p "Presione cualquier tecla para cerrar esta ventana..."
echo
exit $codigo
