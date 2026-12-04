FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system smarttrip && useradd --system --gid smarttrip --no-create-home smarttrip
COPY --chown=smarttrip:smarttrip target/smarttrip-runtime.jar /app/app.jar
USER smarttrip
ENV PORT=8080 SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
