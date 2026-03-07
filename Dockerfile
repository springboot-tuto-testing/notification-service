# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

# Install Maven
RUN apk add --no-cache maven

# Copy shared-lib and install it first
COPY shared-lib/ shared-lib/
RUN mvn -f shared-lib/pom.xml install -DskipTests -q

# Copy service source
COPY notification-service/ notification-service/
RUN mvn -f notification-service/pom.xml package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/notification-service/target/*.jar app.jar
ENV JAVA_OPTS="-Xmx192m -Xms96m"
EXPOSE 3003
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
