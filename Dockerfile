FROM maven:3.9.16-eclipse-temurin-25-alpine AS build

WORKDIR /project

COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B dependency:go-offline

COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B clean package -DskipTests

FROM eclipse-temurin:25.0.3_9-jre-alpine

RUN apk add --no-cache dumb-init \
    && addgroup --system javauser \
    && adduser -S -s /bin/false -G javauser javauser

WORKDIR /app

COPY --from=build --chown=javauser:javauser /project/target/*.jar /app/java-application.jar

USER javauser

EXPOSE 8080

ENTRYPOINT ["dumb-init", "--"]
CMD ["java", "-jar", "java-application.jar"]