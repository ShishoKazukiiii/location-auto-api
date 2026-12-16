# location-auto-api

API de gestion des locations automobiles : les clients, les véhicules et les contrats de location.
Projet du cours *Architecture logicielle*, écrit en Java 21 avec Spring Boot 4, en **architecture
hexagonale**.

Le front qui l'utilise : [location-auto-front](https://github.com/ShishoKazukiiii/location-auto-front).

## Ce que fait l'API

Une agence loue des véhicules à des clients. L'API enregistre chaque location dans un **contrat** et
applique les règles du métier :

- un véhicule en panne, ou déjà loué sur les mêmes dates, ne peut pas être réservé ;
- une location ne peut pas commencer dans le passé, ni finir avant de commencer ;
- un client ne peut pas être enregistré deux fois (même nom, prénom et date de naissance), et deux
  clients n'ont jamais le même numéro de permis ;
- quand un véhicule tombe en panne, ses locations à venir sont annulées ;
- chaque nuit, les locations du jour démarrent, et celles dont le véhicule n'est pas rendu à temps
  passent en retard.
- le client est prévenu quand sa réservation est confirmée, quand son véhicule est en retard et quand son
  contrat est annulé : le métier publie un **événement**, qu'un lecteur traite à part, sans faire attendre
  la réponse.

Un contrat passe par ces états :

```mermaid
stateDiagram-v2
    [*] --> PENDING : réservation
    PENDING --> IN_PROGRESS : jour du départ
    PENDING --> CANCELLED : annulation, panne, véhicule non rendu
    IN_PROGRESS --> COMPLETED : retour du véhicule
    IN_PROGRESS --> LATE : date de fin dépassée
    LATE --> COMPLETED : retour du véhicule
```

## L'architecture en une image

Les règles du métier sont au centre, en Java pur. La technique (le web, la base de données) est autour,
et se branche sur le métier par des interfaces : les **ports**.

```mermaid
flowchart LR
    F["Front, Postman"] -- "HTTP + JSON" --> C["Contrôleurs REST<br/>adapter.in"]
    S["Planificateur nocturne<br/>adapter.in"] --> PI
    EV["Lecteur d'événements<br/>adapter.in"]
    C --> PI["Ports IN"]
    subgraph D ["domain : les règles, sans Spring"]
        PI --> SV["Services"] --> PO["Ports OUT"]
    end
    PO -.implémenté par.-> A["Adapters JPA<br/>adapter.out"] --> DB[("Base H2")]
    PO -.implémenté par.-> W["Écrivain d'événements<br/>adapter.out"] -. "asynchrone" .-> EV
```

| Package | Rôle |
|---|---|
| `domain` | Les règles de location, en Java pur, et leurs ports |
| `adapter.in` | Les entrées : l'API REST, le planificateur, et le lecteur d'événements qui prévient le client |
| `adapter.out` | Les sorties : l'enregistrement en base avec JPA, et la publication des événements |
| `application` | L'assemblage des objets au démarrage |
| `demo` | Les outils de démonstration, actifs seulement avec le profil `demo` |

## Lancer

Prérequis : **Java 21**. Maven n'est pas nécessaire : le projet fournit son propre lanceur (`mvnw`).

Sous Windows :

```
.\mvnw.cmd spring-boot:run
```

Sous macOS ou Linux :

```
./mvnw spring-boot:run
```

On peut aussi lancer `LocationAutoApiApplication` depuis IntelliJ.

L'API répond sur <http://localhost:8081/api/v1>. La base est en mémoire : un jeu de données est
rechargé à chaque démarrage. Pour vérifier qu'elle tourne, ouvrir
<http://localhost:8081/api/v1/vehicles> : la réponse **401** est normale, l'API attend un jeton (voir
ci-dessous). Le front l'envoie tout seul.

## Routes

L'API est **RESTful** : elle respecte les cinq règles REST du cours. Toutes les adresses commencent par
`/api/v1`.

| Verbe et adresse | Action |
|---|---|
| `GET`, `POST` `/customers` | Lister, créer un client |
| `GET /customers/{id}/contracts` | Les contrats d'un client |
| `GET`, `POST` `/vehicles` | Lister, créer un véhicule |
| `GET /vehicles/{registrationNumber}/contracts` | Les contrats d'un véhicule |
| `PATCH /vehicles/{registrationNumber}` avec `{"state": "BROKEN_DOWN"}` | Déclarer une panne |
| `GET`, `POST` `/contracts` | Lister, créer un contrat |
| `PATCH /contracts/{id}` avec `{"state": "CANCELLED"}` | Annuler un contrat en attente |
| `PATCH /contracts/{id}` avec `{"state": "COMPLETED"}` | Enregistrer le retour du véhicule |

Chaque ressource se lit aussi seule : `/customers/{id}`, `/vehicles/{registrationNumber}`,
`/contracts/{id}`. Chaque réponse contient des liens (`links`) vers les ressources liées : un contrat
pointe vers son client et son véhicule.

**Le jeton.** Chaque requête doit porter l'en-tête `Authorization: Bearer location-auto-demo`. Sans lui,
l'API répond `401`. En production, on fixerait un autre jeton avec la variable d'environnement
`API_TOKEN`.

Exemple de réservation :

```
POST /api/v1/contracts
{"customerId": 1, "registrationNumber": "AA-111-AA", "startDate": "2027-01-10", "endDate": "2027-01-15"}
```

Réponses : `201` si le contrat est créé, `400` si la demande est incorrecte (champ manquant, dates
incohérentes), `401` si le jeton manque, `404` si le client ou le véhicule n'existe pas, `409` si la location est impossible avec
les données existantes (véhicule en panne ou déjà loué). Les erreurs suivent le format
standard *Problem Details* (RFC 9457).

## Tester

```
./mvnw test
```

51 tests : 30 tests unitaires des règles (sans Spring, en une fraction de seconde), 3 tests
d'architecture, qui vérifient que le domaine ne dépend d'aucune technologie, et 18 tests d'intégration,
qui envoient de vraies requêtes HTTP.

## Pour en savoir plus

| Document | Contenu |
|---|---|
| [DECISIONS.md](DECISIONS.md) | Chaque choix d'architecture, avec les alternatives écartées et pourquoi |
| [EXPLICATION.md](EXPLICATION.md) | Un guide pas à pas : l'architecture hexagonale, les design patterns, les tests, REST, l'événementiel, et le pourquoi et le comment de chacun de nos choix |
| [SOUTENANCE.md](SOUTENANCE.md) | Le déroulé de notre soutenance |
| [LECTURE.md](LECTURE.md) | Dans quel ordre lire ces documents pour préparer la soutenance |
