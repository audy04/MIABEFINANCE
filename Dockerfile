# Build stage
FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Copy Maven wrapper and dependencies
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Copy frontend configuration files
COPY package.json .
COPY package-lock.json .
COPY tsconfig*.json ./
COPY vite.config.mts .

# Copy sonar and source code
COPY sonar-project.properties .
COPY src src

# Build the application
RUN chmod +x ./mvnw
RUN ./mvnw clean package -Pprod -Dmaven.test.skip=true -Dmodernizer.skip=true

# Run stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
COPY docker-entrypoint.sh /docker-entrypoint.sh

# Make the entrypoint script executable
RUN chmod +x /docker-entrypoint.sh

# Expose port (Render will use $PORT environment variable)
EXPOSE 8080

# Use the entrypoint script
ENTRYPOINT ["/docker-entrypoint.sh"]
CMD ["java", "-Xmx512m", "-Xms256m", "-Dserver.port=${PORT:-8080}", "-Dspring.profiles.active=prod", "-jar", "app.jar"]
