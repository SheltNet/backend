# syntax=docker/dockerfile:1

# ---------- build ----------
FROM gradle:8.14-jdk21-alpine AS build

WORKDIR /src

COPY gradlew gradle.properties settings.gradle.kts build.gradle.kts ./
COPY gradle/ gradle/
COPY src/ src/

# gradle cache
RUN --mount=type=cache,target=/root/.gradle,sharing=locked \
    ./gradlew --no-daemon buildFatJar

# ---------- runtime ----------
FROM eclipse-temurin:21-jre-alpine AS runtime

RUN mkdir -p /config /data \
    && command -v wget

WORKDIR /app

COPY --from=build /src/build/libs/app.jar ./app.jar

ENV PORT=8080

EXPOSE $PORT

ENTRYPOINT ["java", "-jar", "app.jar"]
