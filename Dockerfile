
# Image officielle Java 17
FROM eclipse-temurin:17-jre-jammy

# Polices nécessaires à Apache POI pour l'export Excel
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
       fontconfig fonts-dejavu-core \
    && rm -rf /var/lib/apt/lists/*

# Répertoire de travail
WORKDIR /app

# Chemin du JAR construit par Maven
ARG JAR_FILE=target/taskflow-1.2.0.jar

# Copier le JAR dans l'image
COPY ${JAR_FILE} /app/taskflow.jar

# Créer les répertoires de données et d'export
RUN mkdir -p /app/data /app/exports

# Démarrer TaskFlow
ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
