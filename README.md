# location-auto-api

API de gestion des locations automobiles : clients, véhicules et contrats.
Java 21, Spring Boot 4, architecture hexagonale.

## Lancer

```
./mvnw spring-boot:run
```

L'API répond sur `http://localhost:8081/api/v1`. La base est en mémoire : un jeu de données est chargé à
chaque démarrage.

## Tester

```
./mvnw test
```

## Organisation

| Package | Rôle |
|---|---|
| `domain` | Les règles de location, en Java pur, et leurs ports |
| `adapter.in` | Les entrées : API REST et planificateur |
| `adapter.out` | La sortie : enregistrement en base avec JPA |
| `application` | L'assemblage au démarrage |
| `demo` | Les outils de démonstration, actifs seulement avec le profil `demo` |

`ArchitectureTest` vérifie que le domaine ne dépend d'aucune technologie.

## Routes

| Verbe et adresse | Action |
|---|---|
| `GET`, `POST` `/customers` | Lister, créer un client |
| `GET`, `POST` `/vehicles` | Lister, créer un véhicule |
| `POST /vehicles/{registrationNumber}/breakdown` | Déclarer une panne |
| `GET`, `POST` `/contracts` | Lister, créer un contrat |
| `POST /contracts/{id}/cancel` | Annuler un contrat en attente |
| `POST /contracts/{id}/return` | Enregistrer le retour du véhicule |

Chaque ressource se lit aussi seule : `/customers/{id}`, `/vehicles/{registrationNumber}`,
`/contracts/{id}`.

Les choix d'architecture sont justifiés dans [DECISIONS.md](DECISIONS.md).
