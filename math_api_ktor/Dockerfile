
# Stage 1: Build the Kotlin application
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy the complete Ktor project
COPY . .

# Build the application
RUN chmod +x gradlew && ./gradlew --no-daemon clean installDist

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/build/install/math_api_ktor/ ./

EXPOSE 8080

CMD ["sh", "-c", "exec /app/bin/math_api_ktor -port=${PORT:-8080}"]
