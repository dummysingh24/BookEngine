
# ==========================================
# STAGE 1: BUILD
# ==========================================
FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /workspace

# Copiamo i file necessari per Maven
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

# Rendiamo eseguibile Maven Wrapper
RUN chmod +x mvnw

# Compiliamo l'applicazione
# I test sono già eseguiti dalla CI di GitHub
RUN ./mvnw -B -DskipTests package


# ==========================================
# STAGE 2: RUNTIME
# ==========================================
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Creiamo un utente non root
RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app app

# Copiamo solamente il JAR compilato
COPY --from=build \
    /workspace/target/bookengine-0.0.1-SNAPSHOT.jar \
    /app/app.jar

# L'applicazione non deve girare come root
USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

