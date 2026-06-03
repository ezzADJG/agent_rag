FROM gradle:jdk25 AS build
WORKDIR /app
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY gradle ./gradle
COPY src ./src
RUN gradle installDist --no-daemon -x test

FROM eclipse-temurin:25-jre-alpine AS runtime
WORKDIR /app
COPY --from=build /app/build/install/agent_rag /app
EXPOSE 8080
CMD ["/app/bin/agent_rag"]
