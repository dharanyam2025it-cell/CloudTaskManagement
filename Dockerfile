# Production Lightweight Dockerfile for CloudTask Spring Boot Application
FROM eclipse-temurin:21-jre-alpine

# Set working directory
WORKDIR /app

# Add a non-root system user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Copy pre-compiled fat JAR
COPY target/cloudtask-1.0.0.jar app.jar

# Set ownership to non-root user
RUN chown -R appuser:appgroup /app

USER appuser

# Expose default Spring Boot application port
EXPOSE 8080

# Run JVM with container memory limits awareness
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
