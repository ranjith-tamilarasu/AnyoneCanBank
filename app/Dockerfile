# Stage 1: Build the Spring Boot application
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace

# Copy Maven configuration first for dependency caching
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy source code and package the application
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

# Create a non-root runtime user
RUN groupadd --system spring && \
    useradd --system --gid spring spring && \
    mkdir -p /app/logs && \
    chown -R spring:spring /app

# Copy only the packaged JAR
COPY --from=build --chown=spring:spring \
    /workspace/target/*.jar /app/app.jar

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]