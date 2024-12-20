# First stage: Build the application
FROM maven:3.8.6 AS build-stage
LABEL name=ecv-payee-service

# Build Environment Variables
ENV MYSQL_DATABASE=ecv_instantpymt

WORKDIR /app

# Copy project files
COPY ecv-payee-service/pom.xml .
COPY ecv-payee-service/src ./src/

# Build the application
RUN mvn package -DskipTests

# Second stage: Run the application
FROM openjdk:19-jdk-slim-buster

# Install required tools and services
RUN apt-get update && apt-get install -y \
    curl telnet nano tcpdump less coreutils bash redis redis-tools mariadb-server && \
    apt-get clean && rm -rf /var/lib/apt/lists/*

# Set environment variables for MySQL
ENV MYSQL_ROOT_PASSWORD=rootpassword
ENV MYSQL_DATABASE=ecv_instantpymt
ENV MYSQL_USER=root
ENV MYSQL_PASSWORD=ecv_payee

# Working directory
WORKDIR /app

# Copy the built jar from the first stage
COPY --from=build-stage /app/target/*.jar ecv-payee-service.jar

# Copy additional resources
COPY ecv-payee-service/opentelemetry-javaagent.jar opentelemetry-javaagent.jar
COPY ecv-payee-service/src/main/resources/sql/*.sql docker-entrypoint-initdb.d/
COPY ecv-payee-service/src/main/resources/application.properties application.properties
COPY ecv-payee-service/src/main/resources/application-k8.properties application-k8.properties
COPY ecv-payee-service/src/main/resources/application-dev.properties application-dev.properties
COPY ecv-payee-service/secure/jwt_private.key jwt_private.key
COPY ecv-payee-service/secure/jwt_public.key jwt_public.key

COPY ecv-payee-service/src/main/resources/executables/*.pem /*.pem
COPY ecv-payee-service/src/main/resources/executables/application-dev.properties executables/application-dev.properties
COPY ecv-payee-service/src/main/resources/executables/application.yaml executables/application.yaml
COPY ecv-payee-service/src/main/resources/executables/ecv-api-gateway.jar executables/ecv-api-gateway.jar
COPY ecv-payee-service/src/main/resources/executables/ecv-engine.jar executables/ecv-engine.jar
COPY ecv-payee-service/src/main/resources/executables/eco-shared-library.jar executables/eco-shared-library.jar
COPY ecv-payee-service/src/main/resources/executables/ecv-engine-exec.jar executables/ecv-engine-exec.jar

# Configure MariaDB initialization
RUN mkdir -p /var/run/mysqld && chown -R mysql:mysql /var/run/mysqld

# RUN service list-unit-files | grep -i mariadb
# RUN service list-unit-files | grep -i mysql

# RUN service mysqld start
# RUN service redis-server start
# RUN service mariadb start

# Expose required ports
EXPOSE 8084 8380 3306 8084 8200

# Start MySQL, Redis, and the application
ENTRYPOINT ["sh", "-c", "java -Dspring.profiles.active=k8 -Duser.timezone=GMT -Dhttps.protocols=TLSv1.1,TLSv1.2,TLSv1.3 \
  -Djdk.internal.httpclient.disableHostnameVerification=true \
  -jar ecv-payee-service.jar -spring.config.name=ecv-payee-service \
  -spring.config.location=file:/application.properties && \
  java -Duser.timezone=GMT -Dhttps.protocols=TLSv1.1,TLSv1.2,TLSv1.3 \
         -Djdk.internal.httpclient.disableHostnameVerification=true \
         -jar /executables/ecv-api-gateway.jar -spring.config.name=ecv-api-gateway \
         -spring.config.location=file:executables/application.yaml \
         spring.profiles.active=default && \
  java -Duser.timezone=GMT -Dhttps.protocols=TLSv1.1,TLSv1.2,TLSv1.3 \
           -Djdk.internal.httpclient.disableHostnameVerification=true \
           -jar /executables/ecv-engine.jar -spring.config.name=ecv-engine \
           -spring.config.location=file:executables/application-dev.properties \
           spring.profiles.active=dev"]
