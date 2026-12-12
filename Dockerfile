
# Build the application using Maven and Java 25
FROM maven:3.9.9-eclipse-temurin-25 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn --batch-mode clean package -DskipTests

# Run the application using Java 25
FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /app/target/transfer-service-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
