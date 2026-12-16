FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app

ARG HTTPS_PROXY
COPY pom.xml .
COPY src src
RUN set -e; \
    if [ -n "$HTTPS_PROXY" ]; then \
      hp="${HTTPS_PROXY#*://}"; hp="${hp%/}"; hp="${hp##*@}"; \
      mkdir -p /root/.m2; \
      printf '<settings><proxies><proxy><id>proxy</id><active>true</active><protocol>https</protocol><host>%s</host><port>%s</port></proxy></proxies></settings>' "${hp%:*}" "${hp##*:}" > /root/.m2/settings.xml; \
    fi; \
    mvn -B -q package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
