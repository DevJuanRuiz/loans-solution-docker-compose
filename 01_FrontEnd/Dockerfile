FROM nginx:alpine

# envsubst (gettext)
RUN apk add --no-cache gettext

# Copia archivos estáticos
COPY public/index.html /usr/share/nginx/html/index.html
COPY public/styles.css /usr/share/nginx/html/styles.css
COPY public/app.js /usr/share/nginx/html/app.js

# Copia la plantilla y entrypoint que generará config.js
COPY public/config.js.tmpl /usr/share/nginx/html/config.js.tmpl
COPY docker-entrypoint.sh /docker-entrypoint.d/50-env.sh
RUN chmod +x /docker-entrypoint.d/50-env.sh

EXPOSE 80
