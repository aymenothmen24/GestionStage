# Tests de l'application

## Stratégie

Chaque couche est testée avec l'outil adapté. Les tests utilisent la base MySQL du projet ;
les données créées sont annulées à la fin de chaque test (rollback).

| Classe de test | Couche | Ce qui est vérifié | Tests |
|---|---|---|---|
| `EntityRelationsTests` | Entités JPA | Relations et suppression en cascade | 2 |
| `RepositoryTests` | Repositories | CRUD, recherches et tris | 5 |
| `ServiceTests` | Services | Règles métier, emails uniques, mots de passe | 11 |
| `RestApiTests` | API REST | Codes HTTP, JSON, validation, erreurs | 11 |
| `WebControllerTests` | Contrôleurs MVC et Thymeleaf | Pages, formulaires, redirections | 22 |
| `SecurityTests` | Sécurité | Connexion, rôles, accès aux données d'un autre utilisateur, front JavaScript | 14 |
| `GestionStagesApplicationTests` | Application | Démarrage complet | 1 |

## Lancer les tests

MySQL doit être démarré et la base `gestion_stages` doit exister.

    .\mvnw.cmd test

Résultat du 27/12/2026 (MySQL) : 63 tests, 0 échec.
Résultat du 01/01/2027, après la séparation des deux fronts (base H2 en mémoire) : 65 tests, 0 échec.
Résultat du 02/01/2027, avec le refus d'une réunion pour un stage terminé (base H2 en mémoire) : 66 tests, 0 échec.

## Défauts trouvés et corrigés

| Défaut | Correction |
|---|---|
| Menu de gauche illisible sur ordinateur | Couleur de fond imposée dans `style.css` |
| Session terminée : message d'erreur trop vague | Message qui demande de se reconnecter |
| Date illisible : message technique en anglais | « Valeur incorrecte », dans `messages.properties` |
| Email modifié pendant une session : utilisateur bloqué | Page « Accès refusé » avec un bouton « Se reconnecter » |

## Vérification manuelle

| Rôle | Action | Résultat attendu |
|---|---|---|
| – | Ouvrir `/admin` sans connexion | Page de connexion |
| Administrateur | Ajouter, modifier, supprimer un étudiant | La liste est mise à jour |
| Administrateur | Supprimer une entreprise qui a un stage | Refus avec un message |
| Administrateur | Ajouter un stage avec une date de fin avant le début | Refus avec un message |
| Enseignant | Ouvrir son espace | Seulement ses étudiants |
| Enseignant | Valider les cinq étapes | Le stage passe à « Terminé » |
| Enseignant | Ajouter une réunion à un stage terminé | Refus avec un message |
| Enseignant | Fixer l'avancement d'un stage à 60 % | La barre change sans recharger la page |
| Étudiant | Ouvrir `/admin` | « Accès refusé » |
