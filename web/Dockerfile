# Збірка з кореня репозиторію: docker build -f web/Dockerfile -t mpf-labs-web .
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY . .
RUN mvn -B -ntp -DskipTests package -pl web -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN adduser -D app
USER app
COPY --from=build /src/web/target/web-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70", "-jar", "app.jar"]
