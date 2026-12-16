# Étape 1 : compiler le jar
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

# Proxy de l'école : Docker le passe en argument de build (voir docs/architecture.md).
ARG HTTPS_PROXY
COPY pom.xml .
COPY src src
RUN set -e; \
    if [ -n "$HTTPS_PROXY" ]; then \
      hp="${HTTPS_PROXY#*://}"; hp="${hp%/}"; hp="${hp##*@}"; \
      export MAVEN_OPTS="-Dhttps.proxyHost=${hp%:*} -Dhttps.proxyPort=${hp##*:} -Dhttp.proxyHost=${hp%:*} -Dhttp.proxyPort=${hp##*:}"; \
    fi; \
    mvn -B -q package -DskipTests

# Étape 2 : image légère qui lance le jar
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
