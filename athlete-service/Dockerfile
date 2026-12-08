FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY athlete-service /app/athlete-service

WORKDIR /app/athlete-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/athlete-service/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
