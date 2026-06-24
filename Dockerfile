# ─────────────────────────────────────────
# Stage 1: Build the JAR
# ─────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

# Copy pom first (layer caching)
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

# Download dependencies first (cached unless pom changes)
RUN mvn dependency:go-offline -B

# Copy source and build
COPY src ./src
RUN mvn clean package -DskipTests -B

# ─────────────────────────────────────────
# Stage 2: Run the JAR
# ─────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Create uploads directory
RUN mkdir -p uploads/certificates uploads/gallery

# Copy built JAR from builder stage
COPY --from=builder /app/target/cseams-1.0.0.jar app.jar

# Expose port (Koyeb uses PORT env variable)
EXPOSE 8080

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]
