FROM gradle:8.7-jdk21 AS builder
WORKDIR /workspace
COPY . .
RUN gradle :services:circleguard-notification-service:bootJar --no-daemon
RUN cp "$(ls services/circleguard-notification-service/build/libs/*.jar | grep -v plain | head -n1)" /workspace/app.jar

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /workspace/app.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
