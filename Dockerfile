# First stage: build the application
FROM maven:3.8.6 AS build-stage
LABEL name=ecv-payee-service


WORKDIR /
# Copy to the container folder
COPY ecv-payee-service/pom.xml ./
COPY ecv-payee-service/src/ ./src/
RUN mvn package -DskipTests

FROM openjdk:19-jdk-slim-buster
WORKDIR /
RUN apt-get update
RUN apt-get upgrade -y
RUN apt-get install -y curl telnet nano tcpdump less coreutils bash redis redis-tools mariadb-server
RUN systemctl start mariadb.service
RUN systemctl start redis.service
EXPOSE 8084
EXPOSE 8380
ARG JAR=ecv-payee-service-0.0.1-SNAPSHOT.jar
COPY --from=build-stage ecv-payee-service/target/*.jar ecv-payee-service.jar
COPY ecv-payee-service/opentelemetry-javaagent.jar /opentelemetry-javaagent.jar

COPY ecv-payee-service/src/main/resources/*.properties /application.properties
COPY secure/*.key /*.key


ENTRYPOINT ["java","-Duser.timezone=GMT", "-Dhttps.protocols=TLSv1.1,TLSv1.2,TLSv1.3", "-Djdk.internal.httpclient.disableHostnameVerification=true", "-jar","/ecv-payee-service.jar", "-spring.config.name=ecv-payee-service", "-spring.config.location=file:/application.properties", "spring.profiles.active=dev"]

# docker run -p 8084:8084 registry.gitlab.com/ice-team/ext-dev-fwa-cluster/sundailventure/ecobank-ene-negelec:1233098801