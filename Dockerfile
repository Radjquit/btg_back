ARG TOOLCHAIN_VERSION=25

FROM --platform=$BUILDPLATFORM maven:3.10.0-eclipse-temurin-${TOOLCHAIN_VERSION}-alpine AS build

WORKDIR /project

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY . .
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:${TOOLCHAIN_VERSION}-jre-alpine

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
