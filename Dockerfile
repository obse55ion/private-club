
# Stage 1: Build Spring Boot application
FROM maven:3.10.2-eclipse-temurin-27 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Extract Spring Boot layers
FROM bellsoft/liberica-openjre-alpine:27-cds AS layers

WORKDIR /application

COPY --from=build /build/target/*.jar application.jar

RUN java -Djarmode=tools -jar application.jar \
    extract --layers --destination extracted

# Stage 3: Runtime
FROM bellsoft/liberica-openjre-alpine:27-cds

WORKDIR /application

# Create non-root user
RUN adduser -S spring-user

# Copy application layers
COPY --from=layers --chown=spring-user /application/extracted/dependencies/ ./
COPY --from=layers --chown=spring-user /application/extracted/spring-boot-loader/ ./
COPY --from=layers --chown=spring-user /application/extracted/snapshot-dependencies/ ./
COPY --from=layers --chown=spring-user /application/extracted/application/ ./

USER spring-user

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "application.jar"]