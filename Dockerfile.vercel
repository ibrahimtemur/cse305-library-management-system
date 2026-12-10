# Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
# Student No(s)#: 231805033, 231805026
# General Comments: Multi-stage OCI container build for Vercel Container runtime deployment of the Spring Boot 3.5 LMS demo.

FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre
RUN groupadd --system app && useradd --system --gid app --home-dir /app --shell /sbin/nologin app
WORKDIR /app
COPY --from=builder --chown=app:app /build/target/library-management-system-*.jar /app/app.jar
COPY --chown=app:app data/seed /app/data/seed
USER app
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java -XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
