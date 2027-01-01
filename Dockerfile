# Étape 1 : compiler l'application avec Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# Les dépendances sont téléchargées à part : Docker les garde en mémoire si pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
# Le JavaScript, le CSS et les images sont dans le conteneur du front (Nginx)
RUN rm -rf src/main/resources/static
# Les tests ont besoin de MySQL : on les lance avant, avec "mvnw test"
RUN mvn -B -ntp package -DskipTests

# Étape 2 : image finale, avec seulement Java et l'application
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
# Par sécurité, l'application ne tourne pas en administrateur (root)
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
