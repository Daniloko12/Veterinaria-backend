#!/usr/bin/env bash
# Apaga los contenedores MySQL de los microservicios.
#   ./detener-bases.sh            -> apaga todos
#   ./detener-bases.sh productos  -> apaga solo el de productos
set -euo pipefail
MOTOR="$(command -v podman || command -v docker || true)"
[ -z "$MOTOR" ] && { echo "[ERROR] Necesitas Podman o Docker."; exit 1; }
BASES="usuarios:3307 productos:3308 ordenes:3309 contacto:3310 blog:3311 imagenes:3312 carrito:3313"
for par in $BASES; do
  nombre="${par%%:*}"
  if [ -n "${1:-}" ] && [ "$1" != "$nombre" ]; then continue; fi
  "$MOTOR" stop "mysql-$nombre" >/dev/null 2>&1 && echo " mysql-$nombre: apagado" || echo " mysql-$nombre: ya estaba apagado"
done
