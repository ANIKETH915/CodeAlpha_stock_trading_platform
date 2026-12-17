FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN apk upgrade --no-cache \
    && addgroup -S tradeflow \
    && adduser -S -G tradeflow -H tradeflow
COPY --from=build /workspace/target/tradeflow-backend.jar /app/tradeflow-backend.jar

USER tradeflow
EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/tradeflow-backend.jar"]
