# Guide de lecture — préparer la soutenance

Ce document est pour le groupe. Il dit **dans quel ordre lire** les documents du projet pour le
comprendre et présenter sa partie.

**Le principe :** tout le monde lit le même socle (environ 1 h 30), puis chacun approfondit sa partie
(environ 1 h). On va du plus simple au plus technique.

```mermaid
flowchart LR
    E1["1. Le sujet<br/>15 min"] --> E2["2. Le projet<br/>qui tourne<br/>15 min"]
    E2 --> E3["3. L'architecture<br/>45 min"]
    E3 --> E4["4. Sa partie<br/>1 h"]
    E4 --> E5["5. Répéter<br/>30 min"]
```

## Étape 1 — Comprendre le sujet (15 min, tout le monde)

| Ordre | Document | Quoi lire | Pourquoi |
|---|---|---|---|
| 1 | **Le sujet du TP** (le PDF fourni par le professeur) | En entier | Le besoin du métier : clients, véhicules, contrats, et les règles demandées |
| 2 | [README.md](README.md) | En entier | Ce que fait l'API, les états d'un contrat, l'architecture en une image |

## Étape 2 — Voir le projet tourner (15 min, tout le monde)

| Ordre | Document | Quoi faire |
|---|---|---|
| 3 | [README du front](https://github.com/ShishoKazukiiii/location-auto-front) | Lancer l'API et le front sur son ordinateur |
| 4 | Le site, onglet **« Nos choix »** | Parcourir les 12 écrans (flèche droite pour avancer) |
| 5 | Le site, onglet **« Démo guidée »** | Lancer les 10 scénarios et lire ce que chacun montre |

Voir le projet tourner avant la théorie rend tout le reste plus concret.

## Étape 3 — Comprendre l'architecture (45 min, tout le monde)

Dans [EXPLICATION.md](EXPLICATION.md), dans cet ordre :

| Ordre | Section | Pourquoi |
|---|---|---|
| 6 | **1. Le problème à résoudre** et **2. L'idée en une image** | Pourquoi l'hexagone, avec l'image du restaurant |
| 7 | **4.1 à 4.4**, la règle de dépendance | **Le point le plus important** du projet |
| 8 | **5**, le voyage d'une requête « réserver un véhicule » | Le trajet réel dans notre code, étape par étape |
| 9 | **13**, tous nos choix en un coup d'œil | Le pourquoi et le comment de chaque choix, en un tableau |
| 10 | **8**, le quiz de 20 questions | Vérifier qu'on a compris, avec les corrigés |

**Pourquoi tout le monde :** le jury peut poser une question sur l'architecture à n'importe lequel d'entre
nous.

## Étape 4 — Préparer sa partie (1 h, chacun la sienne)

| Partie | Dans EXPLICATION.md | Dans DECISIONS.md | Slides du cours | Code à ouvrir dans IntelliJ |
|---|---|---|---|---|
| **1. Le besoin et l'architecture** | Sections 3, 6, 7 et 12 (l'événementiel) | ADR-001, 002, 008, 009, 026, 027 | 4 à 48, surtout 18 à 32 (événementiel et MCP) | `ArchitectureTest`, `ContractRepository`, `ContractPersistenceAdapter` |
| **2. Le trajet d'une requête** | Section 11, REST et RESTful | ADR-005, 016, 019, 022, 025 | 10 à 17 | `ContractController`, `RestExceptionHandler`, `ApiTokenFilter`, `ContractRestMapper` |
| **3. Les design patterns** | Section 9, les design patterns | ADR-018, 023, 026, 027 | 49 à 68 | `DomainConfiguration`, `DemoClock`, `RequestLoggingFilter`, `CustomerNotificationListener` |
| **4. Les tests et le bilan** | Section 10, les tests | ADR-024 | 69 à 74 | `PeriodTest`, `ContractServiceTest`, `InMemoryContractRepository`, `RecordingEventPublisher` |

[DECISIONS.md](DECISIONS.md) se lit **ADR par ADR**, pas en entier. Chaque ADR explique un choix, ce qui a
été écarté, et pourquoi : c'est exactement le format de réponse attendu par le jury.

## Étape 5 — Répéter (30 min, chacun puis ensemble)

Dans [SOUTENANCE.md](SOUTENANCE.md) :

1. **Son texte à dire** : le dire à voix haute, avec ses propres mots, et se chronométrer (2 min 30).
2. **« Pour comprendre » et « Questions probables » de sa partie**, ainsi que les questions de la
   partie 1, que tout le monde doit connaître.
3. **Une répétition complète à quatre**, avec les démos et le chronomètre.

## Ce qui n'est pas à lire

- **L'onglet « Pour le groupe »** du site : une version interactive d'EXPLICATION.md. Utile en
  complément, pas nécessaire.
- **DECISIONS.md en entier** : seuls les ADR de sa partie comptent.

## En résumé

Le sujet → [README.md](README.md) → lancer le site → [EXPLICATION.md](EXPLICATION.md) sections 1, 2, 4, 5,
13 et le quiz → sa section et ses ADR → son texte dans [SOUTENANCE.md](SOUTENANCE.md) → la répétition.
