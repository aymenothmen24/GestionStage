# Gestion des stages et suivi des étudiants

Mini-projet Spring Boot (IIT, 2026-2027).

## Prérequis

- Java 21
- Maven n'est pas obligatoire : le projet contient Maven Wrapper (`mvnw`)

## Base de données

1. Démarrer MySQL dans XAMPP (port 3306).
2. Créer la base une seule fois, dans phpMyAdmin (onglet SQL) :

```sql
CREATE DATABASE gestion_stages CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Les tables sont créées automatiquement par l'application. Connexion : `root`, sans mot de passe
(à adapter dans `application.properties` si besoin).

## Lancer l'application

Windows : `.\mvnw.cmd spring-boot:run`
Linux / macOS : `./mvnw spring-boot:run`

Puis ouvrir http://localhost:8080

## Lancer avec Docker Compose

Seul Docker Desktop est nécessaire : ni Java, ni Maven, ni XAMPP.

```
docker compose up --build -d
```

Puis ouvrir http://localhost:8081. Le premier lancement télécharge les images et peut être long.

L'application a deux fronts, avec la même connexion et le même menu :

| Front | Adresses | Conteneur |
|---|---|---|
| Thymeleaf (SSR) | `/login`, `/admin`, `/teacher`, `/student` | `app` (Spring Boot, avec l'API `/api`) |
| JavaScript (CSR) | `/csr/*.html` | `front` (Nginx) |

Nginx reçoit toutes les requêtes et transmet à `app` celles qui ne sont pas pour le front JavaScript.

| Action | Commande |
|---|---|
| Voir l'état des conteneurs | `docker compose ps` |
| Voir les messages de l'application | `docker compose logs -f app` |
| Voir les requêtes reçues par le front | `docker compose logs -f front` |
| Arrêter en gardant les données | `docker compose down` |
| Arrêter et **effacer les données** | `docker compose down -v` |

Pour voir les tables : phpMyAdmin sur http://localhost:8082 (utilisateur `stages`, mot de passe `stages123`).

La base de Docker est séparée de celle de XAMPP : elle est vide au premier lancement.

Pour changer les mots de passe, créer un fichier `.env` à côté de `docker-compose.yml`, **avant le premier
lancement** (il n'est pas envoyé sur GitHub) :

```
DB_PASSWORD=...
DB_ROOT_PASSWORD=...
ADMIN_EMAIL=...
ADMIN_PASSWORD=...
```

## Se connecter

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@example.com` | `admin123` |
| Enseignant, étudiant | Email de sa fiche | Donné par l'administrateur dans la fiche |

Le compte de l'administrateur se change dans `application.properties`.

## Lancer les tests

Windows : `.\mvnw.cmd test`
Linux / macOS : `./mvnw test`

## Répartition du travail

Dossier Java : `src/main/java/com/iit/stages`. Ressources : `src/main/resources`.

| Étudiant | Rôle | Dossiers |
|---|---|---|
| 1 | SSR et interface web | `controller`, `templates`, `static/css`, `static/images` |
| 2 | API REST et CSR | `restcontroller`, `dto`, `static/js`, `static/csr` |
| 3 | Métier, persistance et intégration | `entity`, `repository`, `service`, fichiers Docker |

Fichiers communs, à modifier seulement après accord du groupe :
`pom.xml`, `application.properties`, `config`, `README.md`, `docs`.
