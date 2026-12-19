FROM maven:3.9.12-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package

FROM eclipse-temurin:21-jre

WORKDIR /app

# Upgrade vulnerable Ubuntu OS packages
RUN apt-get update && \
    DEBIAN_FRONTEND=noninteractive apt-get install -y --only-upgrade \
        login \
        passwd \
        libc-bin \
        libc6 \
        libc-gconv-modules-extra \
        locales && \
    rm -rf /var/lib/apt/lists/*

# Create non-root application user
RUN groupadd --system spring && \
    useradd --system --gid spring spring

COPY --from=build --chown=spring:spring \
    /app/target/enterprise-product-api-1.0.0.jar app.jar

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]