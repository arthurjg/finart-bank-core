FROM eclipse-temurin:25-jdk-alpine

ARG ENV

ENV DATABASE_HOST=db-finart-bank-core-postgres
ENV BROKER_HOST=kafka_broker

ENV APP_NAME=finart-bank-core-api

RUN addgroup -S spring && adduser -S spring -G spring    

USER spring:spring

ARG JAR_FILE=app/target/*jar
COPY ${JAR_FILE} app.jar

RUN echo "ENV=${ENV}"

ENTRYPOINT ["java","-Xms128M","-Xmx128M","-jar", "-Dspring.profiles.active=${ENV}", "/app.jar"]
