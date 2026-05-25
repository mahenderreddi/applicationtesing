# ─────────────────────────────────────────────
# Stage 1: BUILD  (compiles the code, makes JAR)
# ─────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS build

# Set working directory inside the container
WORKDIR /app

# Copy pom.xml first (so Maven downloads dependencies only when pom changes)
COPY pom.xml .

# Download all dependencies (cached layer — speeds up future builds)
RUN mvn dependency:go-offline -B

# Copy all source code
COPY src ./src

# Build the JAR, skip tests (tests already run in CI pipeline)
RUN mvn clean package -DskipTests

# ─────────────────────────────────────────────
# Stage 2: RUN  (lean image — only the JAR)
# ─────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

# Set working directory inside container
WORKDIR /app

# Copy only the JAR from the build stage (keeps image small)
COPY --from=build /app/target/applicationtesting-0.0.1-SNAPSHOT.jar app.jar

# Expose port 8080 (Spring Boot default)
EXPOSE 8080

# Command to run the app
ENTRYPOINT ["java", "-jar", "app.jar"]
