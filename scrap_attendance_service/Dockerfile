FROM maven:3.9.6-eclipse-temurin-21 AS build
LABEL authors="thelema"

WORKDIR /workspace

COPY common ./common
COPY scrap_attendance_service ./scrap_attendance_service

WORKDIR /workspace/common
RUN mvn clean install -DskipTests

WORKDIR /workspace/scrap_attendance_service
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY --from=build /workspace/scrap_attendance_service/target/*.jar app.jar

EXPOSE 8085

ENTRYPOINT ["java","-jar","app.jar"]