# The pipeline tests with the Java version of the eclipse-temurin image below.
FROM --platform=$BUILDPLATFORM maven:3.10.0-eclipse-temurin-25-alpine AS build

WORKDIR /project

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY . .
RUN mvn -B clean package -DskipTests

# The pipeline always rebuilds the stage named "final", to get the latest security updates.
FROM eclipse-temurin:25.0.5.1_2-jre-alpine AS final

RUN apk upgrade --no-cache \
    && apk add --no-cache dumb-init \
    && addgroup --system javauser \
    && adduser -S -s /bin/false -G javauser javauser

WORKDIR /app

COPY --from=build --chown=javauser:javauser /project/target/*.jar /app/java-application.jar

USER javauser

EXPOSE 8080

ENTRYPOINT ["dumb-init", "--"]
CMD ["java", "-jar", "java-application.jar"]
