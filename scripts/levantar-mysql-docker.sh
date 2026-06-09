#!/usr/bin/env bash
# Levanta MySQL local en Docker para la practica 6.
# Credenciales: root / root (coinciden con perfil local del pom.xml)

set -e

CONTAINER_NAME="mysql-practica6"
ROOT_PASSWORD="root"

if docker ps -a --format '{{.Names}}' | grep -qx "$CONTAINER_NAME"; then
  echo "Contenedor $CONTAINER_NAME ya existe. Iniciando..."
  docker start "$CONTAINER_NAME" >/dev/null
else
  echo "Creando contenedor MySQL..."
  docker run -d \
    --name "$CONTAINER_NAME" \
    -e MYSQL_ROOT_PASSWORD="$ROOT_PASSWORD" \
    -p 3306:3306 \
    mysql:8.0 >/dev/null
fi

echo "Esperando que MySQL responda..."
for i in $(seq 1 30); do
  if docker exec "$CONTAINER_NAME" mysqladmin ping -uroot -p"$ROOT_PASSWORD" --silent 2>/dev/null; then
    break
  fi
  sleep 2
done

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
docker exec -i "$CONTAINER_NAME" mysql -uroot -p"$ROOT_PASSWORD" < "$SCRIPT_DIR/crear-bd-local.sql"

echo "Listo. Base jyaa_practica6_local creada en localhost:3306 (root/root)."
