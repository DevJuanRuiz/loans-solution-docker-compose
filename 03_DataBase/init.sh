#!/bin/bash
set -euo pipefail
IFS=$'\n\t'

# Vars requeridas
: "${MSSQL_SA_PASSWORD:?Se requiere MSSQL_SA_PASSWORD}"
: "${ACCEPT_EULA:=Y}"
: "${MSSQL_PID:=Express}"

SQLCMD="/usr/local/bin/sqlcmd"   # o /opt/mssql-tools18/bin/sqlcmd si prefieres
SENTINEL="/var/opt/mssql/.init-done"
SQL_DIR="/docker-entrypoint-initdb.d"

echo "[init] Iniciando SQL Server en background..."
/opt/mssql/bin/sqlservr &           # arranca en segundo plano
SQL_PID=$!

# Esperar readiness con backoff
echo "[init] Esperando a que SQL Server acepte conexiones..."
ATTEMPTS=60
SLEEP=2
for ((i=1; i<=ATTEMPTS; i++)); do
  if $SQLCMD -S localhost -U sa -P "$MSSQL_SA_PASSWORD" -l 3 -Q "SELECT 1" -b -C >/dev/null 2>&1; then
    echo "[init] SQL Server listo."
    break
  fi
  echo "  -> aún no disponible, reintentando ($i/$ATTEMPTS)..."
  sleep "$SLEEP"
done

# Falla si no está listo
if ! $SQLCMD -S localhost -U sa -P "$MSSQL_SA_PASSWORD" -l 3 -Q "SELECT 1" -b -C >/dev/null 2>&1; then
  echo "[init][ERROR] No se pudo conectar a SQL Server."
  kill "$SQL_PID" || true
  exit 1
fi

# Ejecutar scripts solo la primera vez
if [ -d "$SQL_DIR" ] && [ ! -f "$SENTINEL" ]; then
  echo "[init] Ejecutando scripts en $SQL_DIR ..."
  # Orden alfabético: 01_*.sql, 02_*.sql...
  shopt -s nullglob
  for f in "$SQL_DIR"/*.sql; do
    echo "  -> Ejecutando: $(basename "$f")"
    # -d master asegura contexto de master, tus scripts pueden hacer CREATE DATABASE/USE...
    $SQLCMD -S localhost -U sa -P "$MSSQL_SA_PASSWORD" -l 10 -d master -i "$f" -b -C
  done
  touch "$SENTINEL"
  echo "[init] Scripts ejecutados. Marcado $SENTINEL."
else
  echo "[init] No hay scripts o ya fueron ejecutados; se omite."
fi

# Reemplazar el shell por sqlservr (foreground) para señales correctas
echo "[init] Manteniendo sqlservr en foreground."
wait "$SQL_PID"
