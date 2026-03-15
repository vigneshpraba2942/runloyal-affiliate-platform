FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /app

COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle settings.gradle ./
COPY src ./src

RUN ./gradlew clean bootJar --no-daemon

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

ENV DB_URL=jdbc:postgresql://db:5432/runloyal \
    DB_USER=postgres \
    DB_PASSWORD=postgres \
    DB_POOL_SIZE=20 \
    PORT=8080

COPY --from=build /app/build/libs/runloyal-affiliate-platform-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]

