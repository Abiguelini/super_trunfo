# ==============================================================================
# Build multi-stage do back-end (Java 21 + Spring Boot 3)
# Estágio 1: compila e empacota o JAR usando Maven + JDK 21.
# Estágio 2: gera uma imagem final enxuta contendo apenas o JRE 21 e o JAR.
# ==============================================================================

FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copia primeiro o pom.xml para aproveitar o cache de camadas do Docker nas dependências
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
