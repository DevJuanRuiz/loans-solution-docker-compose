# =========================
# Stage 1: Build (Maven + JDK 21)
# =========================
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copia sólo los archivos mínimos para aprovechar cache en dependencias
COPY pom.xml .
# Si el proyecto es multimódulo, copia los poms hijos también (opcional)
# COPY */pom.xml ./
RUN mvn -B -q -DskipTests dependency:go-offline

# Copia el resto del código fuente
COPY src ./src

# Permite seleccionar perfil de Spring en build (por ejemplo: -Pdocker)
ARG MAVEN_ARGS=""
RUN mvn -B -DskipTests package ${MAVEN_ARGS}

# =========================
# Stage 2: Runtime (JRE 21)
# =========================
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Copia el jar construido en la etapa anterior
# Si el nombre del jar varía, copiamos el único .jar del target
COPY --from=build /workspace/target/*.jar /app/app.jar

EXPOSE 8080

# Inyecta flags por variable de entorno, p.ej. -Xms256m -Xmx512m
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
