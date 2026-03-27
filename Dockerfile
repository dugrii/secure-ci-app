# ─────────────────────────────────────────────────────────────────
# STAGE 1: Build Stage
# Uses full JDK for compilation; result is discarded from final image
# ─────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /build

# Copy Maven wrapper and POM first (leverages Docker layer caching)
COPY mvnw pom.xml ./
COPY .mvn .mvn

# Download dependencies separately to maximise layer cache reuse
RUN ./mvnw dependency:go-offline -B --no-transfer-progress

# Copy source code and build
COPY src ./src
RUN ./mvnw package -DskipTests --no-transfer-progress \
    && mv target/*.jar target/app.jar

# ─────────────────────────────────────────────────────────────────
# STAGE 2: Runtime Stage
# Minimal Alpine image; no JDK, no Maven, no build tools
# ─────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime

# Security hardening: update packages to remove known CVEs
RUN apk update && apk upgrade --no-cache \
    && apk add --no-cache dumb-init \
    && rm -rf /var/cache/apk/*

# Create non-root user and group (UID/GID 1001)
RUN addgroup --system --gid 1001 appgroup \
    && adduser --system --uid 1001 --ingroup appgroup --no-create-home appuser

WORKDIR /app

# Copy only the final JAR from the builder stage
COPY --from=builder --chown=appuser:appgroup /build/target/app.jar app.jar

# Ensure no world-writable files
RUN chmod 550 /app && chmod 440 /app/app.jar

# Drop privileges: run as non-root
USER appuser

# Expose application port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=30s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# Secrets are NOT in the image — inject at runtime via environment variables:
# docker run -e DB_PASSWORD=$SECRET -e API_KEY=$SECRET secure-ci-app
# Use Docker secrets or a secrets manager (Vault, AWS Secrets Manager) in production.

# Use dumb-init to handle PID 1 signal handling properly
ENTRYPOINT ["dumb-init", "--"]
CMD ["java", \
     "-XX:+UseContainerSupport", \
     "-XX:MaxRAMPercentage=75.0", \
     "-Djava.security.egd=file:/dev/./urandom", \
     "-jar", "app.jar"]
