# ---------- Stage 1: Build ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copy Gradle wrapper dulu (layer caching: tidak berubah tiap edit source)
COPY gradlew gradlew.bat ./
COPY gradle/ ./gradle/
RUN chmod +x gradlew

# Download dependencies (cached kecuali build.gradle berubah)
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
RUN ./gradlew dependencies --no-daemon || true

# Copy source & build
COPY src/ ./src/
RUN ./gradlew bootJar --no-daemon

# ---------- Stage 2: Runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Ambil jar hasil build
COPY --from=build /app/build/libs/*.jar app.jar

# Spring profile aktif di container
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
