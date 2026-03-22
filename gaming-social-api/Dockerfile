# ─────────────────────────────────────────────
# Stage 1 — Build the JAR with Maven
# ─────────────────────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /build

# Copy dependency manifests first so Docker caches the layer
COPY pom.xml .
COPY src ./src

# Build, skipping tests (tests require a live DB)
RUN apk add --no-cache maven && \
    mvn -B package -DskipTests --no-transfer-progress

# ─────────────────────────────────────────────
# Stage 2 — Minimal JRE runtime image
# ─────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine AS runtime

# Create a non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy the fat JAR from the build stage
COPY --from=builder /build/target/gaming-social-api-1.0.0.jar app.jar

# Create the uploads directory and set ownership
RUN mkdir -p /app/uploads/avatars /app/uploads/screenshots /app/uploads/listings && \
    chown -R appuser:appgroup /app

USER appuser

# Expose the Spring Boot port
EXPOSE 8080

# Tune JVM for container memory limits
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseContainerSupport -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
