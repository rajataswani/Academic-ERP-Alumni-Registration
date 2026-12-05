FROM node:22-alpine AS frontend
WORKDIR /ui
COPY frontend/ ./
RUN npm install --no-audit --no-fund && npm run build
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY --from=frontend /ui/dist/ ./src/main/resources/static/
RUN mvn -B -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/alumni-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
