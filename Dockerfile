FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY shared-lib/ shared-lib/
COPY notification-service/ notification-service/
COPY pom.xml .
COPY shared-lib/pom.xml shared-lib/pom.xml
COPY notification-service/pom.xml notification-service/pom.xml
RUN apk add --no-cache maven && \
    mvn -pl shared-lib install -DskipTests -q && \
    mvn -pl notification-service package -DskipTests -q -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/notification-service/target/*.jar app.jar
ENV JAVA_OPTS="-Xmx192m -Xms96m"
EXPOSE 3003
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
