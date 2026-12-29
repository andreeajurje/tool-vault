# Builds any service: docker build --build-arg SERVICE=inventory .
FROM eclipse-temurin:17-jdk AS build
WORKDIR /build
COPY . .
ARG SERVICE
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    sh mvnw --batch-mode --no-transfer-progress -pl "$SERVICE" -am package -DskipTests

FROM eclipse-temurin:17-jre-alpine
RUN adduser -S app
USER app
WORKDIR /app
ARG SERVICE
COPY --from=build /build/$SERVICE/target/$SERVICE.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
