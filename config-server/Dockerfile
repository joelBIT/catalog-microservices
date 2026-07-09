# Build stage
FROM maven:3.6.3-openjdk-17-slim AS build
WORKDIR /usr/app
COPY . .
RUN mvn clean package

# Run stage
FROM amazoncorretto:17-alpine-jdk
COPY --from=build /usr/app/target/config-server.jar config-server.jar
ENTRYPOINT ["java","-jar","/config-server.jar"]