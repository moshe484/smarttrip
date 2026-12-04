
# ==========================================
# Stage 1 - Build SmartTrip with Maven
# ==========================================

FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

COPY pom.xml .

RUN mvn -B dependency:go-offline

COPY src ./src

RUN mvn -B clean package -DskipTests \
    && cp target/smarttrip-0.0.1-SNAPSHOT.jar /build/app.jar


# ==========================================
# Stage 2 - Production Runtime
# ==========================================

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system smarttrip \
    && useradd --system \
       --gid smarttrip \
       --no-create-home smarttrip \
    && mkdir -p /app/documents \
    && chown -R smarttrip:smarttrip /app

COPY --from=builder \
     --chown=smarttrip:smarttrip \
     /build/app.jar /app/app.jar

USER smarttrip

ENV PORT=8080

ENV SPRING_PROFILES_ACTIVE=prod

ENV SMARTTRIP_STORAGE_ROOT=/app/documents

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
