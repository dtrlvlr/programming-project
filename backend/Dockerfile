FROM gcc:14 AS matcher-build
WORKDIR /src
COPY native/matcher.c native/matcher.h native/matcher_cli.c ./
RUN gcc -std=c99 -O2 -Wall -Wextra matcher.c matcher_cli.c -o matcher_cli

FROM maven:3.9-eclipse-temurin-17 AS app-build
WORKDIR /workspace
COPY backend/pom.xml .
COPY backend/src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=app-build /workspace/target/popolink-backend-0.0.1-SNAPSHOT.jar app.jar
COPY --from=matcher-build /src/matcher_cli /app/native/matcher_cli
RUN mkdir -p /app/uploads/animals
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
