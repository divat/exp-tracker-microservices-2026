
# syntax=docker/dockerfile:1

# -------------------------------
# Stage 1: Build application
# -------------------------------
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copy Maven descriptor first.
# This layer is reused when only Java source changes.
COPY pom.xml .

# Download dependencies and retain them in BuildKit cache.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests dependency:go-offline

# Copy application source after dependency resolution.
COPY src ./src

# Package application using cached Maven dependencies.
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests package


# -------------------------------
# Stage 2: Runtime application
# -------------------------------
FROM eclipse-temurin:17-jre

WORKDIR /app

# Run as non-root user.
RUN useradd --system --uid 10001 appuser

COPY --from=build --chown=10001:10001 \
    /app/target/*.jar app.jar

USER 10001

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
