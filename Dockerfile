# Stage 1 — Build karo
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# pom.xml pehle copy karo — dependencies cache hogi
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Source code copy karo
COPY src ./src

# Build karo (tests skip)
RUN mvn clean package -DskipTests

# -------------------------------------------

# Stage 2 — Sirf JAR run karo (lightweight)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# JAR copy karo
COPY --from=builder /app/target/*.jar app.jar

# Port expose karo
EXPOSE 8080

# Run karo production profile ke saath
ENTRYPOINT ["java", "-Dspring.profiles.active=prod", "-jar", "app.jar"]