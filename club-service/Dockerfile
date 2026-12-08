FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY club-service /app/club-service

WORKDIR /app/club-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/club-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
