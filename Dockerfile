# First stage: build the application
FROM maven:3.8.6 AS build-stage
LABEL name=ecv-payee-service

# Set environment variables for MySQL
ENV MYSQL_ROOT_PASSWORD=rootpassword
ENV MYSQL_DATABASE=ecv_instantpymt
ENV MYSQL_USER=root
ENV MYSQL_PASSWORD=ecv_payee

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
CMD service start mariadb
CMD service start redis

COPY ecv-payee-service/src/main/resources/sql/*.sql /tmp/sql/

# Create the database and run the SQL script using a custom initialization
RUN /bin/bash -c "mysqld --initialize-insecure --user=mysql \
    && mysqld --skip-networking & \
    sleep 10 \
    && mysql -u root -e 'CREATE DATABASE ${MYSQL_DATABASE};' \
    && mysql -u root -e \"CREATE USER '${MYSQL_USER}'@'%' IDENTIFIED BY '${MYSQL_PASSWORD}'; GRANT ALL PRIVILEGES ON ${MYSQL_DATABASE}.* TO '${MYSQL_USER}'@'%';\" \
    && mysql -u root ${MYSQL_DATABASE} < /tmp/sql/schema.sql"

EXPOSE 8084
EXPOSE 8380
EXPOSE 3306
ARG JAR=ecv-payee-service-0.0.1-SNAPSHOT.jar
COPY --from=build-stage target/*.jar ecv-payee-service.jar
COPY ecv-payee-service/opentelemetry-javaagent.jar /opentelemetry-javaagent.jar

COPY ecv-payee-service/src/main/resources/*.properties /application.properties
COPY ecv-payee-service/secure/*.key /*.key


ENTRYPOINT ["java","-Duser.timezone=GMT", "-Dhttps.protocols=TLSv1.1,TLSv1.2,TLSv1.3", "-Djdk.internal.httpclient.disableHostnameVerification=true", "-jar","/ecv-payee-service.jar", "-spring.config.name=ecv-payee-service", "-spring.config.location=file:/application.properties", "spring.profiles.active=dev"]
