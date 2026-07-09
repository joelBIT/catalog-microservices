# Build stage
FROM maven:3.6.3-openjdk-17-slim AS build
WORKDIR /usr/app
COPY . .
RUN mvn clean package

# Run stage
FROM amazoncorretto:17-alpine-jdk
COPY --from=build /usr/app/target/auth-service.jar auth-service.jar
ENTRYPOINT ["java","-jar","/auth-service.jar"]