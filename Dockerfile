 # ---- Stufe 1: Anwendung bauen ----
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace

# Maven-Wrapper und Abhängigkeiten kopieren
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw
RUN ./mvnw -B -q dependency:go-offline

# Quellcode kopieren und Anwendung bauen
COPY src src
RUN ./mvnw -B -q package -DskipTests

# ---- Stufe 2: Anwendung ausführen ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Eigenen Benutzer für mehr Sicherheit erstellen
RUN addgroup -S spring && adduser -S spring -G spring

# Gebaute Anwendung kopieren
COPY --from=build /workspace/target/*.jar app.jar

USER spring

EXPOSE 8080

# Zustand der Anwendung regelmäßig prüfen
HEALTHCHECK --interval=10s --timeout=3s --start-period=30s --retries=3 \
    CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]

