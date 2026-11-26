# Stage 1: Build the JAR using Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

# Build directly while caching the local Maven repo on your host machine
RUN --mount=type=cache,target=/root/.m2 mvn clean package -DskipTests -B

# Stage 2: Run the JAR with a lightweight JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Security best practice: run as a non-root user in production
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copy only the built JAR from Stage 1
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Use container-aware JVM memory settings
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
