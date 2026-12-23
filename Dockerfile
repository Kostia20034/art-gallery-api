# The recipe for packing the backend so it runs the same on any computer.

# Step 1: build the program inside Docker, because the built file is not in git
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Step 2: keep only the finished program and Java to run it, which stays smaller
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
