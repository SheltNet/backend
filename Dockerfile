# ---------- build ----------
FROM gradle:8.14-jdk21-alpine AS build
WORKDIR /src
COPY . .
# gradle cache
RUN --mount=type=cache,target=/root/.gradle \
    ( ./gradlew --no-daemon shadowJar || ./gradlew --no-daemon build -x test )

# search any assembled jar (prioritizing fat/ALL) and place it in /src/out/app.jar
RUN set -eux; \
    mkdir -p /src/out; \
    JAR="$(find . -type f \
        \( -path '*/build/libs/*-all.jar' -o -path '*/build/libs/*-shadow.jar' -o -path '*/build/libs/*-fat.jar' -o -path '*/build/libs/*.jar' \) \
        | head -n1)"; \
    [ -n "$JAR" ]; \
    cp "$JAR" /src/out/app.jar

# ---------- runtime ----------
FROM eclipse-temurin:21-jre-alpine AS runtime

ENV HTTP_PORT=8080

WORKDIR /app
# copy the assembled jar from the build stage
COPY --from=build /src/out/app.jar /app/app.jar

EXPOSE $HTTP_PORT
ENTRYPOINT ["java", "-jar", "app.jar"]
