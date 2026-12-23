#build image from already built mvn pkg
FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --create-home --uid 1001 ranjith

COPY --chown=ranjith:ranjith target/*.jar app.jar

USER ranjith

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
