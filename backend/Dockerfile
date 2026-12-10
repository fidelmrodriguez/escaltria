FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/duxusdesafio-0.0.1-SNAPSHOT.war app.war
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.war"]
