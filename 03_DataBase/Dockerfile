# mssql/Dockerfile
FROM mcr.microsoft.com/mssql/server:2019-latest

# Variables obligatorias
ENV ACCEPT_EULA=Y \
    MSSQL_PID=Express

# Instalar mssql-tools18 para tener sqlcmd
# La imagen base es Debian/Ubuntu; instalamos herramientas de línea
USER root
RUN apt-get update \
 && apt-get install -y curl apt-transport-https gnupg2 software-properties-common \
 && curl https://packages.microsoft.com/keys/microsoft.asc | apt-key add - \
 && curl https://packages.microsoft.com/config/ubuntu/22.04/prod.list > /etc/apt/sources.list.d/mssql-release.list \
 && apt-get update \
 && ACCEPT_EULA=Y apt-get install -y mssql-tools18 unixodbc-dev \
 && echo 'export PATH="$PATH:/opt/mssql-tools18/bin"' >> /etc/profile \
 && ln -s /opt/mssql-tools18/bin/sqlcmd /usr/local/bin/sqlcmd \
 && rm -rf /var/lib/apt/lists/*

# Copia de scripts SQL y entrypoint
# Todos los .sql en /docker-entrypoint-initdb.d se ejecutarán en orden por init.sh
COPY scripts/*.sql /docker-entrypoint-initdb.d/
COPY init.sh /init.sh
RUN chmod +x /init.sh

# Puerto por defecto
EXPOSE 1433

# Arranque
CMD ["/bin/bash", "/init.sh"]
