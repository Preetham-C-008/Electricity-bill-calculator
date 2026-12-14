# Stage 1: build the JAR with Maven (this happens on the cloud server, not on your laptop)
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Stage 2: small image that only runs the JAR
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/electricity-bill-calculator.jar app.jar
# Keep memory use low so it fits on a free hosting plan.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70"
EXPOSE 8080
# The app reads the PORT variable given by the host (see server.port in application.properties).
CMD ["java", "-jar", "app.jar"]
