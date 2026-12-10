# One image for Render: the React build is served by Spring Boot from the same jar.

# 1. Build the React app.
FROM node:24-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# 2. Build the Spring Boot jar, with the React build in its static/ folder.
FROM eclipse-temurin:25-jdk AS backend
WORKDIR /app/backend
COPY backend/mvnw ./
COPY backend/.mvn .mvn
COPY backend/pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY backend/src src
COPY --from=frontend /app/frontend/dist src/main/resources/static
RUN ./mvnw -B -q package -DskipTests

# 3. Run on a small JRE image as a non-root user.
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --no-create-home app
COPY --from=backend /app/backend/target/backend-0.0.1-SNAPSHOT.jar app.jar
USER app
# Render's free instance has 512 MB: cap the heap at 60% of it, use the
# single-threaded collector and Java 25's compact object headers to save memory.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:+UseCompactObjectHeaders -Xss512k"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
