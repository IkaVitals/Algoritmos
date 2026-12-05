# syntax=docker/dockerfile:1

# Etapa 1: compila o backend (e o framework de estruturas de dados) com Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Copia só os POMs primeiro para aproveitar o cache de dependências do Maven
COPY pom.xml pom.xml
COPY framework-estrutura-dados/pom.xml framework-estrutura-dados/pom.xml
COPY backend/pom.xml backend/pom.xml
RUN mvn -q -pl backend -am dependency:go-offline || true

# Copia o código-fonte dos módulos
COPY framework-estrutura-dados framework-estrutura-dados
COPY backend backend

RUN mvn -q -pl backend -am clean package -DskipTests

# Etapa 2: imagem de execução enxuta (apenas o JRE)
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/backend/target/backend-1.0.0.jar app.jar
COPY data /data

ENV HIDROWAZE_DATA_DIR=/data
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "if [ -n \"$HIDROWAZE_DB_PASSWORD_FILE\" ] && [ -f \"$HIDROWAZE_DB_PASSWORD_FILE\" ]; then export HIDROWAZE_DB_PASSWORD=\"$(cat \"$HIDROWAZE_DB_PASSWORD_FILE\")\"; fi; exec java -jar app.jar"]
