FROM gradle:8.7-jdk21 AS builder
WORKDIR /workspace
COPY . .
RUN gradle :services:circleguard-promotion-service:bootJar --no-daemon
RUN cp "$(ls services/circleguard-promotion-service/build/libs/*.jar | grep -v plain | head -n1)" /workspace/app.jar

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=builder /workspace/app.jar app.jar
EXPOSE 8088
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
