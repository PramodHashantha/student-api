# ---------- Stage 1: build ----------
# Full JDK + Maven, used only to compile and package the jar.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Download dependencies first so Docker can cache this layer
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Build the application (tests already run in the CI pipeline)
COPY src ./src
RUN mvn -B -q package -DskipTests


# ---------- Stage 2: runtime ----------
# Small official JRE-only image: no compiler, no Maven, smaller attack surface.
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Unprivileged user (no root inside the container)
RUN addgroup -S app && adduser -S app -G app

# Amazon RDS CA certificates, so the app can verify the database's TLS certificate
ADD https://truststore.pki.rds.amazonaws.com/global/global-bundle.pem /app/certs/global-bundle.pem
RUN chmod 755 /app/certs && chmod 644 /app/certs/global-bundle.pem

# Copy only the built jar from the build stage
COPY --from=build --chown=app:app /build/target/*.jar /app/app.jar

USER app

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
