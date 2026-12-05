#!/usr/bin/env bash
# =====================================================================
#  Veterinaria San Marcos - Enciende UN SERVIDOR MySQL POR MICROSERVICIO
#  con contenedores (Podman o Docker). Cada servidor es un contenedor
#  distinto, con su propio puerto y su propio volumen de datos.
#  Si un contenedor se detiene, solo falla su microservicio.
#
#  Uso:  ./iniciar-bases.sh
#  Para apagarlos: ./detener-bases.sh   (o ./detener-bases.sh productos)
# =====================================================================
set -euo pipefail

MOTOR="$(command -v podman || command -v docker || true)"
if [ -z "$MOTOR" ]; then
  echo "[ERROR] Necesitas Podman o Docker instalado."
  exit 1
fi
IMAGEN="docker.io/library/mysql:8.4"
BASES="usuarios:3307 productos:3308 ordenes:3309 contacto:3310 blog:3311 imagenes:3312 carrito:3313"

printf "\n %-22s %-7s %s\n" "Servidor" "Puerto" "Base de datos"
printf " %-22s %-7s %s\n" "----------------------" "-------" "-------------"
for par in $BASES; do
  nombre="${par%%:*}"
  puerto="${par##*:}"
  contenedor="mysql-$nombre"
  if "$MOTOR" ps -a --format '{{.Names}}' | grep -qx "$contenedor"; then
    "$MOTOR" start "$contenedor" >/dev/null
  else
    "$MOTOR" run -d --name "$contenedor" \
      -p "127.0.0.1:$puerto:3306" \
      -e MYSQL_ALLOW_EMPTY_PASSWORD=yes \
      -v "$contenedor-datos:/var/lib/mysql" \
      "$IMAGEN" \
      --innodb-buffer-pool-size=32M --performance-schema=OFF --skip-log-bin \
      --max-allowed-packet=32M --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci >/dev/null
  fi
  printf " %-22s %-7s %s\n" "$contenedor" "$puerto" "${nombre}_db"
done

echo
echo " Esperando a que todos respondan..."
for par in $BASES; do
  nombre="${par%%:*}"
  for _ in $(seq 1 90); do
    if "$MOTOR" exec "mysql-$nombre" mysqladmin -u root ping >/dev/null 2>&1; then
      break
    fi
    sleep 1
  done
done
echo " Listo. Ya puedes iniciar eureka-server, los microservicios y el api-gateway."
