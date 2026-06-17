# Dream Support backend — multi-stage Docker build.
#
# Stage 1 builds the fat JAR using Maven against the source tree. Stage 2
# copies the JAR into a slim JRE image so the runtime container is small
# (~200 MB) and contains no build tools.
#
# Used by Render (render.yaml → runtime: docker) and locally via
# `docker build` if you want to reproduce the same image on your laptop.

# ---------- Stage 1: build ----------
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom first and pre-fetch dependencies so subsequent rebuilds reuse the
# Maven cache layer when only Java source changes.
COPY pom.xml .
RUN mvn -B -e -q dependency:go-offline

COPY src ./src
RUN mvn -B -e -q clean package -DskipTests

# ---------- Stage 2: runtime ----------
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# The Spring Boot Maven plugin always names the artifact
# <artifactId>-<version>.jar; we glob to stay version-agnostic.
COPY --from=build /app/target/*.jar app.jar

# Render injects $PORT at runtime; the JVM reads it via application.yaml.
EXPOSE 8081

# Shell form so $JAVA_OPTS expands. -Xmx400m leaves headroom for the JVM on
# Render's 512 MB free tier; override via the JAVA_OPTS env var if needed.
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
