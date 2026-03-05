# Stage 1: Build
FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline -B
COPY src src
RUN ./mvnw package -DskipTests -B

# Stage 2: Runtime
FROM eclipse-temurin:25-jre-alpine AS runtime
WORKDIR /app
RUN addgroup -S coworking && adduser -S coworking -G coworking && mkdir -p /app/logs
COPY --from=builder /app/target/*.jar app.jar
RUN chown -R coworking:coworking /app
USER coworking
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
