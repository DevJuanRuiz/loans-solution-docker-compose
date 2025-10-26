# 🏦 Sistema de Préstamos – Despliegue con Docker Compose

Este documento explica cómo **construir las imágenes** y **levantar los contenedores** del sistema de préstamos compuesto por:  
- Frontend (`loan-web`)  
- Microservicios backend (`ms-loans-api`, `ms-pricing-api`)  
- Base de datos (`loan-db`)  

> **Arquitectura (resumen):**  
> `loan-web` → consume `ms-loans-api` → que a su vez consume `ms-pricing-api`.  
> Ambos microservicios usan **SQL Server 2019 Express** (`loan-db`).

---

## 1️⃣ Prerrequisitos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

- **Docker Desktop 24+** con **Docker Compose v2**.  
- **Visual Studio Code** (opcional, para edición).  
- Puertos libres:
  - 9030 → frontend  
  - 8081 y 8082 → backend  
  - 1433 → SQL Server  

---

## 2️⃣ Estructura del Proyecto

```
.
├── 01_FrontEnd/
│   └── Dockerfile
│
├── 02_Backend/
│   ├── ms-pricing-api/
│   │   └── Dockerfile
│   └── ms-loans-api/
│       └── Dockerfile
│
├── 03_DataBase/
│   └── Dockerfile
│
└── docker-compose.yml
```

Cada carpeta contiene su propio `Dockerfile` que define cómo se construye la imagen del servicio.

---

## 3️⃣ Archivo `docker-compose.yml`

El archivo orquesta los cuatro servicios del sistema.

### 🔹 Servicio `loan-db`

```yaml
loan-db:
  build:
    context: ./03_DataBase
  environment:
    ACCEPT_EULA: "Y"
    MSSQL_SA_PASSWORD: "YourStrong!Passw0rd"
    MSSQL_PID: "Express"
  ports:
    - "1433:1433"
  volumes:
    - mssqldata:/var/opt/mssql
  networks:
    - loan-net
```

Crea una instancia de **SQL Server Express**, persiste los datos en el volumen `mssqldata` y se conecta a la red interna `loan-net`.

---

### 🔹 Servicio `ms-pricing-api`

```yaml
ms-pricing-api:
  build:
    context: ./02_Backend/ms-pricing-api
  depends_on:
    - loan-db
  environment:
    DB_HOST: "loan-db"
    DB_PORT: "1433"
    DB_NAME: "pricing_db"
    DB_USERNAME: "sa"
    DB_PASSWORD: "YourStrong!Passw0rd"
  ports:
    - "8081:8080"
  networks:
    - loan-net
```

Construye y ejecuta el microservicio de precios.  
Depende de `loan-db` para iniciar después de la base de datos.

---

### 🔹 Servicio `ms-loans-api`

```yaml
ms-loans-api:
  build:
    context: ./02_Backend/ms-loans-api
  depends_on:
    - loan-db
    - ms-pricing-api
  environment:
    DB_HOST: "loan-db"
    DB_PORT: "1433"
    DB_NAME: "loans_db"
    DB_USERNAME: "sa"
    DB_PASSWORD: "YourStrong!Passw0rd"
    PRICING_BASE_URL: "http://ms-pricing-api:8080/pricing"
  ports:
    - "8082:8080"
  networks:
    - loan-net
```

Microservicio principal que gestiona préstamos.  
Consume el servicio de precios y expone el puerto `8082` hacia el host.

---

### 🔹 Servicio `loan-web`

```yaml
loan-web:
  build:
    context: ./01_FrontEnd
  depends_on:
    - ms-loans-api
  environment:
    API_BASE: "http://localhost:8082"
  ports:
    - "9030:80"
  networks:
    - loan-net
```

Frontend desarrollado con Nginx que consume la API principal (`ms-loans-api`) mediante `API_BASE`.  
Disponible desde el navegador en [http://localhost:9030](http://localhost:9030).

---

### 🌐 Red y Volumen

```yaml
networks:
  loan-net:

volumes:
  mssqldata:
```

Define:
- **loan-net** → red interna compartida por los contenedores.  
- **mssqldata** → volumen persistente para los datos de SQL Server.

---

## 4️⃣ Ejecución del Proyecto

Desde la carpeta raíz, ejecuta:

```bash
docker compose up -d --build
```

Esto:
- Construye las imágenes locales.  
- Crea red, volumen y contenedores.  
- Levanta todos los servicios en segundo plano.

Verifica los contenedores activos con:

```bash
docker ps
```

Deberías ver:

```
loan-web         0.0.0.0:9030->80/tcp
ms-loans-api     0.0.0.0:8082->8080/tcp
ms-pricing-api   0.0.0.0:8081->8080/tcp
loan-db          0.0.0.0:1433->1433/tcp
```

---

## 5️⃣ Variables de Entorno

| Servicio | Variable | Descripción / Valor |
|-----------|-----------|----------------------|
| **loan-db** | `MSSQL_SA_PASSWORD` | Contraseña de SQL Server (`YourStrong!Passw0rd`) |
| **ms-pricing-api** | `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | Conexión a SQL Server (`loan-db`, `1433`, `pricing_db`, `sa`, `YourStrong!Passw0rd`) |
| **ms-pricing-api** | `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | Conexión a SQL Server (`loan-db`, `1433`, `loans_db`, `sa`, `YourStrong!Passw0rd`) |
| **ms-loans-api** | `PRICING_BASE_URL` | URL del microservicio de precios |
| **loan-web** | `API_BASE` | URL del backend (`http://localhost:8082`) |

---

## 6️⃣ Detener y Limpiar

Para detener los contenedores:
```bash
docker compose down
```

Para eliminar red y volumen:
```bash
docker compose down -v
```

---
