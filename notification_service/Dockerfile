FROM maven:3.9.6-eclipse-temurin-21 AS build
LABEL authors="thelema"

WORKDIR /workspace

COPY common ./common
COPY notification_service ./notification_service

WORKDIR /workspace/common
RUN mvn clean install -DskipTests

WORKDIR /workspace/notification_service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY --from=build /workspace/notification_service/target/*.jar app.jar

EXPOSE 8086

ENTRYPOINT ["java","-jar","app.jar"]


