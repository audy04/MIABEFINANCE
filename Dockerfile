# --- 1. Frontend (Vue + Vite) ---
FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# --- 2. Backend (Spring Boot) avec le frontend compilé dans static/ ---
FROM maven:3.9.9-eclipse-temurin-21-alpine AS backend
WORKDIR /backend
COPY backend/pom.xml ./
RUN mvn -B -ntp dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /frontend/dist ./src/main/resources/static
RUN mvn -B -ntp package -DskipTests

# --- 3. Image d'exécution ---
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=backend /backend/target/miabefinance.jar app.jar
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh
EXPOSE 8080
ENTRYPOINT ["/docker-entrypoint.sh"]
CMD ["sh", "-c", "java -Xmx512m -Xms256m -Dserver.port=${PORT:-8080} -Dspring.profiles.active=prod -jar app.jar"]
