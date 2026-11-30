FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY contracts /app/contracts
COPY federation-service /app/federation-service
WORKDIR /app/federation-service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/federation-service/target/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]