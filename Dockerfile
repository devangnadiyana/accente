# Builds the app into a container image.
#
#   docker build -t accente .
#   docker run -p 8000:8000 --env-file .env accente
#
# Two stages. The first has Maven and builds the jar. The second has only Java and the jar,
# so the image that is shipped is small and contains no source code.

FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Tests are skipped here because CI has already run them.
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
# Run as an ordinary user, not root.
RUN useradd --system accente && mkdir -p /app/data && chown -R accente /app
USER accente
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "app.jar"]
