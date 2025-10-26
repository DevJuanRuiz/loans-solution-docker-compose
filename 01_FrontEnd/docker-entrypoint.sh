#!/bin/sh
set -e

# Valor por defecto si no se pasó variable
: "${API_BASE:=http://localhost:9097}"

# Renderiza config.js desde la plantilla
envsubst '\$API_BASE' < /usr/share/nginx/html/config.js.tmpl > /usr/share/nginx/html/config.js

echo "[entrypoint] config.js generado con API_BASE=${API_BASE}"