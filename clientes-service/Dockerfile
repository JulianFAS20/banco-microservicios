# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilacion ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY clientes-service/pom.xml clientes-service/
COPY cuentas-service/pom.xml cuentas-service/
COPY clientes-service/src clientes-service/src
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B -q -pl clientes-service -am package -DskipTests

# ---------- Etapa 2: ejecucion ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /workspace/clientes-service/target/clientes-service.jar app.jar
USER app
EXPOSE 8081
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
