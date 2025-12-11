FROM eclipse-temurin:21-jdk AS builder

WORKDIR /app

COPY gradlew .
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts ./


# Download dependencies
RUN chmod +x gradlew
RUN ./gradlew --no-daemon dependencyInsight --dependency spring-boot-starter-web || true


COPY src ./src

RUN ./gradlew --no-daemon clean bootJar


# runtime container
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8081

CMD ["java", "-jar", "app.jar"]