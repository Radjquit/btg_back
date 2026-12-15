FROM maven:3.10.0-eclipse-temurin-25-alpine AS build

WORKDIR /project

# Cached as long as pom.xml is unchanged (dependencies stored in this layer)
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY . .
RUN mvn -B clean package -DskipTests

FROM build AS test
RUN mvn -B verify -Dmaven.test.failure.ignore=true

FROM scratch AS test-reports
COPY --from=test /project/target/surefire-reports /

FROM eclipse-temurin:25-jre-alpine AS runtime

RUN apk add --no-cache dumb-init \
    && addgroup --system javauser \
    && adduser -S -s /bin/false -G javauser javauser

WORKDIR /app

COPY --from=build --chown=javauser:javauser /project/target/*.jar /app/java-application.jar

USER javauser

EXPOSE 8080

ENTRYPOINT ["dumb-init", "--"]
CMD ["java", "-jar", "java-application.jar"]