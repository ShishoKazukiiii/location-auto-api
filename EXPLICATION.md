# Comprendre l'architecture du projet : hexagone, patterns, tests et REST

Ce document s'adresse aux développeurs qui rejoignent le projet **location-auto-api**.
Il explique chaque notion en général, puis comment elle est appliquée dans ce projet.

| Sections | Thème |
|---|---|
| [1](#1-le-problème-à-résoudre) à [4](#4-la-règle-de-dépendance-le-point-le-plus-important) | L'architecture hexagonale : le problème, l'idée, les briques, la règle de dépendance |
| [5](#5-dans-notre-projet) à [8](#8-questions-fréquentes) | Son application chez nous, les erreurs à éviter, les avantages et les coûts, les questions fréquentes |
| [9](#9-les-design-patterns-dans-notre-projet) | Les design patterns : ceux que nous utilisons, et ceux que nous avons écartés |
| [10](#10-les-tests--pourquoi-et-comment) | Les tests : pourquoi et comment |
| [11](#11-rest--pourquoi-et-comment) | REST : pourquoi et comment |

Les choix détaillés et leurs justifications sont dans [DECISIONS.md](DECISIONS.md).

---

## 1. Le problème à résoudre

Dans beaucoup d'applications, le code métier (les règles) est mélangé avec le code technique
(HTTP, base de données, frameworks). Par exemple :

- une règle métier écrite dans un contrôleur REST ne peut pas être réutilisée par un batch ;
- un objet métier annoté `@Entity` doit respecter les contraintes de JPA (constructeur vide,
  setters…), ce qui empêche de garantir qu'il est toujours dans un état valide ;
- changer de base de données ou de framework oblige à modifier le métier ;
- tester une règle simple oblige à démarrer Spring et une base de données.

**L'architecture hexagonale sépare le métier de la technique**, pour que les règles métier puissent
« vivre seules », être testées facilement et continuer à fonctionner si l'on change toute la
technologie autour.

Elle a été proposée par Alistair Cockburn en 2005, sous le nom *Ports & Adapters*.

---

## 2. L'idée en une image

Pense à un **appareil électrique en voyage**.

- L'appareil a une **prise standard** : c'est un **port**. Il ne sait pas dans quel pays il est.
- Dans chaque pays, on utilise un **adaptateur** qui relie cette prise au réseau local :
  c'est un **adapter**.
- Changer de pays = changer d'adaptateur. **L'appareil, lui, ne change pas.**

Dans notre application :

- l'appareil, c'est le **domaine** (les règles métier) ;
- les prises, ce sont les **ports** (des interfaces Java) ;
- les adaptateurs, ce sont les **adapters** (REST, base de données…).

L'hexagone n'a pas de signification mathématique : la forme sert juste à montrer qu'il peut y avoir
autant de « côtés » (de points de connexion) que nécessaire.

### Une deuxième image : le restaurant (pour distinguer Port IN et Port OUT)

L'appareil électrique explique bien les adapters, mais pas la différence entre les deux sortes de
ports. Pour ça, pense à un **restaurant** :

| Dans le restaurant | Dans l'hexagone | Chez nous |
|---|---|---|
| Le **serveur** prend la commande du client et la transmet en cuisine | **Adapter IN** | `ContractController` |
| Le **menu** : la liste de ce que le restaurant sait préparer | **Port IN** | `CreateContractUseCase` |
| La **cuisine** et ses **recettes** | **Domaine** (service + modèle) | `ContractService`, `Vehicle`, `Period` |
| La **liste de courses** du cuisinier : ce dont la cuisine a besoin | **Port OUT** | `ContractRepository` |
| Le **fournisseur** qui livre les ingrédients | **Adapter OUT** | `ContractPersistenceAdapter` |
| Le **gérant** qui, à l'ouverture, choisit le fournisseur et engage le serveur | **Application** (Composition Root) | `DomainConfiguration` |

Ce qu'il faut en retenir :
- le **menu** (Port IN) est consulté par le client : il dit ce qu'on **peut demander** ;
- la **liste de courses** (Port OUT) est écrite par la cuisine : elle dit ce dont la cuisine
  **a besoin**. La cuisine se moque de savoir si les tomates viennent du marché ou d'un grossiste :
  changer de fournisseur ne change pas les recettes ;
- le plat repart vers le client par le **même chemin** que la commande (serveur ← cuisine). La
  liste de courses n'est **pas** la réponse au client : elle sert **pendant** la préparation.

---

## 3. Les briques

| Brique | Rôle | Ce qu'elle a le droit de connaître |
|---|---|---|
| **Domain** | Le cœur : toutes les règles métier. | Rien d'autre que lui-même et Java. |
| **Port IN** | Interface : ce que l'application **sait faire** (un cas d'utilisation, ex. « louer un véhicule »). | Le domaine. |
| **Port OUT** | Interface : ce dont le domaine **a besoin** de l'extérieur (ex. « retrouver un véhicule »). | Le domaine. |
| **Adapter IN** | Reçoit les demandes de l'extérieur (HTTP, messages, batch…) et appelle un Port IN. | Les Ports IN et le modèle du domaine. |
| **Adapter OUT** | Implémente un Port OUT avec une technologie (base de données, API externe…). | Les Ports OUT et le modèle du domaine. |
| **Mapper** | Convertit un objet technique (DTO JSON, entité JPA) en objet du domaine, et inversement. | Les deux modèles qu'il relie. |
| **Application** (*Composition Root*) | Assemble tout au démarrage : branche chaque Adapter OUT sur le Port OUT correspondant. Aucune logique métier. | Tout le monde. |

Deux règles simples :
- **les adapters ne contiennent pas de logique métier** : ils traduisent, ils ne décident pas ;
- **le domaine ne contient pas de technique** : aucun import de Spring, JPA ou autre framework.

---

## 4. La règle de dépendance (le point le plus important)

> **Règle : dans le code, toutes les dépendances pointent vers le domaine. Le domaine, lui, ne
> dépend de rien.**

Cette phrase résume toute l'architecture. Cette section explique ce qu'elle veut dire, pourquoi
elle n'est pas évidente, et comment on la respecte.

### 4.1 « Dépendre de », qu'est-ce que ça veut dire ?

Une classe **A dépend de** une classe **B** quand le code de A **mentionne** B : un `import`, un type
de champ, un paramètre, un `new B()`, un `implements B`…

Conséquence directe : **si B change ou disparaît, A ne compile plus.** Dépendre de quelque chose,
c'est être exposé à ses changements.

D'où l'objectif : le domaine, la partie la plus précieuse, ne doit être exposé aux changements de
**rien d'autre**. Ni de Spring, ni de JPA, ni de la forme du JSON.

### 4.2 Deux sens à ne pas confondre

Il faut regarder l'application de deux façons différentes.

**Vue 1 — À l'exécution : qui appelle qui ?** Une requête traverse l'application de bout en bout :

```
  Requête HTTP
       │
       ▼
  Contrôleur REST                 (adapter.in.rest)
       │ appelle
       ▼
  Service du domaine              (domain.service)
       │ appelle
       ▼
  Adapter de persistance          (adapter.out.persistence)
       │
       ▼
  Base de données
```

**Vue 2 — Dans le code : qui importe qui ?**

```
  adapter.in.rest ──────────▶  domain  ◀────────── adapter.out.persistence
                                  ▲
                                  │
                             application
```

À gauche, les deux vues vont dans le même sens : le contrôleur appelle le domaine **et** l'importe.

À droite, c'est **l'inverse** : à l'exécution le domaine appelle la persistance, mais dans le code
c'est la persistance qui importe le domaine. Ce retournement s'appelle l'**inversion de
dépendance**. Les sections suivantes montrent comment on l'obtient.

### 4.3 Sans inversion : ce qu'on veut éviter

Version « naturelle » : le service du domaine utilise directement le repository JPA.

```java
package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.adapter.out.persistence.repository.ContractJpaRepository;

public class ContractService {

    private final ContractJpaRepository contractJpaRepository;
}
```

Le domaine importe maintenant un package technique. Conséquences :
- remplacer JPA par autre chose oblige à **modifier le métier** ;
- tester une règle métier oblige à **démarrer une base de données** ;
- le modèle métier finit par épouser la forme des tables.

### 4.4 Avec inversion : la solution en 4 étapes

**Étape 1 — Le domaine déclare son besoin**, sous la forme d'une interface (un **Port OUT**), avec
son propre vocabulaire et ses propres objets :

```java
package org.imt.locationautoapi.domain.port.out;

import org.imt.locationautoapi.domain.model.Contract;

public interface ContractRepository {

    List<Contract> findByRegistrationNumber(String registrationNumber);

    Contract save(Contract contract);
}
```

Rien de technique ici : pas de JPA, pas de SQL. Juste « j'ai besoin de retrouver et d'enregistrer
des contrats ».

**Étape 2 — Le service du domaine utilise l'interface, pas l'implémentation.** Il la reçoit par son
constructeur, sans savoir ce qu'il y a derrière :

```java
package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.port.out.ContractRepository;

public class ContractService {

    private final ContractRepository contracts;

    public ContractService(ContractRepository contracts) {
        this.contracts = contracts;
    }
}
```

Tous les imports pointent vers `domain`. Le domaine ne dépend toujours de rien d'extérieur.

**Étape 3 — L'Adapter OUT implémente l'interface du domaine** avec une technologie :

```java
package org.imt.locationautoapi.adapter.out.persistence;

import org.imt.locationautoapi.domain.port.out.ContractRepository;

@Component
public class ContractPersistenceAdapter implements ContractRepository {

    @Override
    public Contract save(Contract contract) {
        ContractEntity saved = contractJpaRepository.save(mapper.toEntity(contract));
        return mapper.toDomain(saved);
    }
}
```

Regarde l'`import` et le `implements` : **c'est l'adapter qui dépend du domaine**, et pas l'inverse.
C'est ici que la flèche se retourne.

**Étape 4 — L'Application branche les deux au démarrage** (Composition Root) :

```java
package org.imt.locationautoapi.application;

@Configuration
public class DomainConfiguration {

    @Bean
    ContractService contractService(ContractRepository contracts) {
        return new ContractService(contracts);
    }
}
```

Au démarrage, Spring voit que `ContractService` a besoin d'un `ContractRepository`. Il cherche une
classe qui implémente cette interface, trouve `ContractPersistenceAdapter`, et la passe au
constructeur. Le domaine reçoit l'adapter **sans jamais avoir connu son nom**.

*Le code ci-dessus est simplifié : les vraies classes du projet ont plus de méthodes et de dépendances, mais suivent exactement ce schéma.*

### 4.5 Ce que ça nous apporte, concrètement

| Situation | Sans inversion | Avec inversion |
|---|---|---|
| Passer de H2 à PostgreSQL, ou à MongoDB | On modifie le domaine | On écrit un nouvel Adapter OUT ; le domaine ne bouge pas |
| Tester une règle métier | Il faut une base de données et Spring | On passe au service une fausse implémentation du port (une liste en mémoire) : test JUnit pur, en quelques millisecondes |
| Ajouter un fournisseur externe (ex. une API d'assurance) | Le métier importe un client HTTP | On déclare un Port OUT, on l'implémente dans un nouvel adapter |

Exemple de fausse implémentation pour les tests, qui suffit à tester `ContractService` sans base :

```java
class InMemoryContractRepository implements ContractRepository {

    private final List<Contract> contracts = new ArrayList<>();

    public List<Contract> findByRegistrationNumber(String registrationNumber) {
        return contracts.stream()
                .filter(c -> c.getRegistrationNumber().equals(registrationNumber))
                .toList();
    }

    public Contract save(Contract contract) {
        contracts.add(contract);
        return contract;
    }
}
```

### 4.6 Et le côté gauche (Adapter IN) ?

À gauche, il n'y a rien à inverser : le contrôleur appelle le domaine et en dépend, c'est déjà le bon
sens. On le fait quand même passer par une **interface** (le **Port IN**, ex.
`CreateContractUseCase`) plutôt que par la classe `ContractService` directement, pour deux raisons :
- le Port IN décrit **ce que l'application sait faire** (slide 42), indépendamment de la façon dont
  c'est codé ;
- le contrôleur peut être testé avec une fausse implémentation du Port IN, sans le vrai domaine.

### 4.7 Comment vérifier que la règle est respectée

Il suffit de **lire les imports** :
- une classe du package `domain` ne doit importer **que** du `domain` et du Java standard
  (`java.util`, `java.time`…) ;
- si tu vois `import org.springframework…`, `import jakarta…` ou
  `import org.imt.locationautoapi.adapter…` dans `domain`, la règle est violée.

Ce contrôle est automatisé : `ArchitectureTest` lit les imports et fait échouer `./mvnw test` si la
règle est violée (voir DECISIONS.md, ADR-008). Pour t'en convaincre, ajoute un import Spring dans une
classe de `domain` et relance les tests.

---

## 5. Dans notre projet

### Le métier

Une agence de location automobile gère trois notions :
- des **clients** (nom, prénom, date de naissance, numéro de permis, adresse) ;
- des **véhicules** (marque, modèle, motorisation, couleur, immatriculation, date d'acquisition,
  état : disponible, en location, en panne) ;
- des **contrats** de location, qui lient un client et un véhicule sur une période (état : en
  attente, en cours, terminé, en retard, annulé).

Avec des règles comme : un véhicule en panne ne peut pas être loué ; un véhicule ne peut être loué
que par un seul client sur une période donnée ; si un véhicule tombe en panne, ses contrats en
attente sont annulés.

### Les packages et leurs fichiers

```
org.imt.locationautoapi
├── LocationAutoApiApplication          ← démarrage Spring Boot
├── domain                              ← le cœur — Java pur
│   ├── model
│   │   ├── Vehicle, Contract          (classes : leur état change)
│   │   ├── Customer, Period           (records : ils ne changent pas)
│   │   └── VehicleState, ContractState (enums)
│   ├── exception
│   │   ├── DomainException, NotFoundException (parents communs)
│   │   ├── InvalidPeriodException, InvalidStateTransitionException
│   │   ├── CustomerAlreadyExistsException, DriverLicenseAlreadyUsedException
│   │   ├── VehicleAlreadyExistsException, VehicleUnavailableException
│   │   └── CustomerNotFoundException, VehicleNotFoundException, ContractNotFoundException
│   ├── port
│   │   ├── in                          (interfaces)
│   │   │   ├── CreateCustomerUseCase, FindCustomerUseCase
│   │   │   ├── CreateVehicleUseCase, FindVehicleUseCase, DeclareVehicleBrokenDownUseCase
│   │   │   └── CreateContractUseCase, CancelContractUseCase, ReturnVehicleUseCase,
│   │   │       FindContractUseCase, StartDueContractsUseCase, CheckLateContractsUseCase
│   │   └── out                         (interfaces)
│   │       └── CustomerRepository, VehicleRepository, ContractRepository
│   └── service
│       └── CustomerService, VehicleService, ContractService
├── adapter
│   ├── in
│   │   ├── rest
│   │   │   ├── CustomerController, VehicleController, ContractController
│   │   │   ├── RestExceptionHandler, CorsConfiguration, RequestLoggingFilter
│   │   │   ├── dto
│   │   │   │   └── CustomerRequest/Response, VehicleRequest/Response, ContractRequest/Response
│   │   │   └── mapper
│   │   │       └── CustomerRestMapper, VehicleRestMapper, ContractRestMapper,
│   │   │           RegistrationNumberFormat
│   │   └── scheduler
│   │       └── ContractScheduler, SchedulingConfiguration
│   └── out
│       └── persistence
│           ├── CustomerPersistenceAdapter, VehiclePersistenceAdapter, ContractPersistenceAdapter
│           ├── entity
│           │   └── CustomerEntity, VehicleEntity, ContractEntity
│           ├── repository              (interfaces)
│           │   └── CustomerJpaRepository, VehicleJpaRepository, ContractJpaRepository
│           └── mapper
│               └── CustomerPersistenceMapper, VehiclePersistenceMapper, ContractPersistenceMapper
├── application
│   └── DomainConfiguration
└── demo                                ← outils de soutenance, hors hexagone (ADR-018)
    └── DemoController, DemoClock, DemoDataLoader
```

### Le rôle de chaque package

| Package | Contient | A le droit d'importer |
|---|---|---|
| `domain.model` | Les objets métier : `Customer`, `Vehicle`, `Contract`, leurs états (`VehicleState`, `ContractState`) et l'objet-valeur `Period` (une date de début et une date de fin, capable par exemple de dire si elle chevauche une autre période). Ils portent les données **et** les règles : on ne peut pas les créer ni les modifier dans un état invalide (ex. un véhicule en panne ne peut pas être loué). | `domain` et Java standard uniquement |
| `domain.exception` | Les exceptions métier, levées quand une règle est violée. `DomainException` est leur parent commun. Ce sont des exceptions Java pures : c'est l'Adapter IN qui les traduit en codes HTTP (409, 404…), le domaine ne connaît pas HTTP. | `domain` et Java standard uniquement |
| `domain.port.in` | Les **Ports IN** : une interface par cas d'utilisation (ex. `CreateContractUseCase` pour louer un véhicule, `DeclareVehicleBrokenDownUseCase` pour déclarer une panne). | `domain` et Java standard uniquement |
| `domain.port.out` | Les **Ports OUT** : les interfaces des besoins du domaine (ex. `VehicleRepository`), écrites avec ses propres objets. | `domain` et Java standard uniquement |
| `domain.service` | Les implémentations des Ports IN, une par notion (`CustomerService`, `VehicleService`, `ContractService`). Elles orchestrent un cas d'utilisation : charger via les Ports OUT, appliquer les règles du modèle, sauvegarder. **Pas de `@Service`** : elles reçoivent leurs Ports OUT par le constructeur. | `domain` et Java standard uniquement |
| `adapter.in.rest` | L'API HTTP/JSON : les contrôleurs (`@RestController`) et `RestExceptionHandler`, qui traduit les exceptions métier en codes HTTP. | `domain.port.in`, `domain.model`, `domain.exception`, Spring Web |
| `adapter.in.rest.dto` | Les objets JSON échangés avec les clients de l'API : `XxxRequest` (ce qu'on reçoit, validé avec Bean Validation) et `XxxResponse` (ce qu'on renvoie). Ils permettent de faire évoluer l'API sans toucher au domaine, et inversement. | Bean Validation |
| `adapter.in.rest.mapper` | Les conversions DTO ↔ objets du domaine. | `adapter.in.rest.dto`, `domain.model` |
| `adapter.in.scheduler` | `ContractScheduler` : des traitements déclenchés automatiquement chaque nuit (« le temps qui passe »). Il détecte les contrats en retard (`CheckLateContractsUseCase`), puis démarre ceux dont la date de début est arrivée (`StartDueContractsUseCase`). C'est un deuxième Adapter IN : il appelle des Ports IN, exactement comme un contrôleur. | `domain.port.in`, `domain.model`, Spring (planification) |
| `adapter.out.persistence` | Les classes `XxxPersistenceAdapter`, qui **implémentent les Ports OUT**. Changer de base de données ne touche que ce package. | `domain.port.out`, `domain.model`, ses sous-packages |
| `adapter.out.persistence.entity` | Les entités JPA (`@Entity`) : la forme des données **en base**, distincte des objets du domaine. | JPA (Jakarta Persistence), les états de `domain.model` |
| `adapter.out.persistence.repository` | Les interfaces Spring Data (`XxxJpaRepository`), dont Spring génère l'implémentation. | `entity`, les états de `domain.model`, Spring Data JPA |
| `adapter.out.persistence.mapper` | Les conversions entité JPA ↔ objets du domaine (cours, slide 45). | `entity`, `domain.model` |
| `application` | La **Composition Root** : `DomainConfiguration` déclare les services du domaine comme beans Spring et leur injecte les Adapters OUT. Aucune logique métier. | Tout |
| `demo` | Les outils de soutenance : avancer l'horloge, lancer le scheduler, recharger les données. Actif seulement avec le profil `demo`. | `domain.port.in`, `domain.model`, Spring |

Le code ne contient pas de commentaires d'architecture : cette documentation est la référence.

### Le jeu de données de démonstration

Au démarrage, l'application charge un jeu de données fictif (voir DECISIONS.md, ADR-014), conçu
pour que **chaque état et chaque règle du sujet** soit visible. Les dates sont relatives au jour du
lancement : **J** = aujourd'hui, **J-3** = il y a 3 jours, **J+5** = dans 5 jours.

Il est écrit dans `src/main/resources/data.sql`.

**Clients**

| # | Nom | Particularité |
|---|---|---|
| C1 | Alice Martin | A un contrat terminé et un contrat à venir |
| C2 | Bruno Petit | A un contrat en cours |
| C3 | Chloé Bernard | A un contrat en retard |
| C4 | David Moreau | Attend un véhicule actuellement en retard |
| C5 | Emma Leroy | A un contrat annulé et un contrat qui démarre aujourd'hui |

**Véhicules**

| # | Véhicule | Immatriculation | État | Pourquoi |
|---|---|---|---|---|
| V1 | Renault Clio | `AA-111-AA` | `AVAILABLE` | Rendu (contrat terminé), réservé pour plus tard |
| V2 | Peugeot 208 | `BB-222-BB` | `RENTED` | Contrat en cours |
| V3 | Citroën C3 | `CC-333-CC` | `RENTED` | Contrat en retard : le client ne l'a pas rendu |
| V4 | Toyota Yaris | `DD-444-DD` | `AVAILABLE` | Son contrat démarre aujourd'hui : le scheduler va le passer `RENTED` |
| V5 | Tesla Model 3 | `EE-555-EE` | `AVAILABLE` | Libre, aucun contrat : pour tester une réservation |
| V6 | Volkswagen Golf | `FF-666-FF` | `BROKEN_DOWN` | En panne : toute réservation doit être refusée |

**Contrats**

| # | Client | Véhicule | Période | État | Ce qu'il illustre |
|---|---|---|---|---|---|
| K1 | C1 | V1 | J-30 → J-23 | `COMPLETED` | Un contrat terminé normalement |
| K2 | C2 | V2 | J-2 → J+5 | `IN_PROGRESS` | Un contrat en cours |
| K3 | C3 | V3 | J-6 → J-1 | `LATE` | Date de fin dépassée, véhicule non rendu |
| K4 | C4 | V3 | J+1 → J+4 | `PENDING` | **Règle du retard** : si V3 n'est pas rendu à J+1, le scheduler annule ce contrat |
| K5 | C1 | V1 | J+3 → J+10 | `PENDING` | Un contrat à venir, normal |
| K6 | C5 | V6 | J+5 → J+8 | `CANCELLED` | **Règle de la panne** : annulé automatiquement quand V6 a été déclaré en panne |
| K7 | C5 | V4 | J → J+4 | `PENDING` | **Démarrage automatique** : le scheduler le passe `IN_PROGRESS` (ADR-013) |

Quelques essais à faire avec ce jeu de données :
- réserver V5 sur n'importe quelle période à venir → accepté ;
- réserver V5 à partir d'hier → refusé (une location ne commence pas dans le passé) ;
- réserver V6 → refusé (véhicule en panne) ;
- réserver V2 de J à J+3 → refusé (chevauche K2) ;
- créer un client avec le même numéro de permis qu'Alice → refusé.

### Exemple complet : le voyage d'une requête « réserver un véhicule »

Pour comprendre le rôle de chaque brique, suivons une vraie demande du début à la fin.

*Les extraits sont simplifiés : les valeurs sont écrites en dur pour suivre l'exemple. Ouvre les vraies
classes à côté pour comparer.*

**Le scénario.** Sur le front, le client n°42 choisit la Clio `AB-123-CD` du 20 au 27 décembre et
clique sur « Réserver ».

#### Étape 1 — La requête HTTP part du front

```
POST /api/v1/contracts
Content-Type: application/json

{
  "customerId": 42,
  "registrationNumber": "AB-123-CD",
  "startDate": "2026-12-20",
  "endDate": "2026-12-27"
}
```

À ce stade, c'est du **texte** qui voyage sur le réseau. Personne ne l'a encore lu.

#### Étape 2 — Spring Boot reçoit la requête (la plomberie de l'Adapter IN)

Notre contrôleur n'est **pas** le premier à voir la requête. Spring Boot fournit toute une chaîne
avant lui :

```
Tomcat (serveur embarqué)        écoute le port 8081, transforme le texte HTTP en objet Java
      │
      ▼
Filtres                          traitements communs : encodage, CORS, sécurité…
      │
      ▼
DispatcherServlet                LE point d'entrée unique de Spring MVC (pattern Front Controller) :
      │                          1. trouve la méthode qui gère « POST /api/v1/contracts »
      │                          2. demande à Jackson de convertir le JSON en ContractRequest
      │                          3. fait vérifier le DTO par Bean Validation (@Valid)
      ▼
ContractController.create(...)   enfin notre code
```

- 📦 **`ContractRequest`** (`adapter.in.rest.dto`) — le **DTO**. Il représente la forme de l'API, le
  contrat passé avec le front. Il est séparé du `Contract` du domaine pour que l'API et le métier
  puissent évoluer indépendamment : renommer un champ JSON ne touche pas au domaine.
- **Bean Validation** vérifie le **format** : identifiant présent, dates valides… Si quelque chose ne
  va pas, la réponse est **400 Bad Request** et le domaine n'est même pas dérangé. Ce n'est **pas** ici
  qu'on vérifie les règles métier (voir DECISIONS.md, ADR-005).

#### Étape 3 — Le contrôleur traduit et passe la main (Adapter IN)

📦 **`ContractController`** (`adapter.in.rest`) et 📦 **`ContractRestMapper`** (`adapter.in.rest.mapper`)

Le contrôleur fait deux choses, et seulement celles-là :

1. il demande au mapper de convertir le DTO en objets du domaine (par exemple une
   `Period` du 20/12 au 27/12) ;
2. il appelle le **Port IN** :

```java
Contract contract = createContractUseCase.create(42L, "AB-123-CD", period);
```

Le contrôleur ne connaît que l'**interface** `CreateContractUseCase`. Il ne sait pas que
`ContractService` se trouve derrière. C'est `DomainConfiguration` (`application`) qui a branché les
deux au démarrage.

> **Rôle de l'Adapter IN** : traduire une demande venue de l'extérieur (ici HTTP/JSON) en appel du
> domaine, puis traduire la réponse dans l'autre sens. Aucune décision métier.

#### Étape 4 — On entre dans l'hexagone (Port IN → service)

📦 **`CreateContractUseCase`** (`domain.port.in`) — le **Port IN** : la porte d'entrée, qui décrit ce
que l'application sait faire.
📦 **`ContractService`** (`domain.service`) — le **service**, qui l'implémente.

À partir d'ici, plus de HTTP, de JSON ni de Spring : uniquement du Java et des règles métier. Le
service déroule le scénario.

**4a. La période est-elle à venir, et le client existe-t-il ?** Le service refuse d'abord une location
qui commencerait dans le passé, puis cherche le client :

```java
if (customerRepository.findById(42L).isEmpty()) {
    throw new CustomerNotFoundException(42L);
}
```

📦 **`CustomerRepository`** (`domain.port.out`) — un **Port OUT**. Le service exprime un besoin
(« donne-moi le client 42 ») sans savoir **comment** on va le chercher : base de données, fichier,
autre service… ce n'est pas son problème.

**4b. Le véhicule existe-t-il ?**

```java
Vehicle vehicle = vehicleRepository.findByRegistrationNumber("AB-123-CD")
        .orElseThrow(() -> new VehicleNotFoundException("AB-123-CD"));
```

**4c. Règle du sujet : un véhicule en panne ne peut pas être loué.**

```java
if (vehicle.isBrokenDown()) {
    throw VehicleUnavailableException.brokenDown("AB-123-CD");
}
```

C'est le **modèle** 📦 `Vehicle` (`domain.model`) qui sait s'il est en panne, grâce à son
`VehicleState`. Le service pose la question, le véhicule répond.

**4d. Règle du sujet : un véhicule ne peut être loué que par un seul client sur une période donnée.**

```java
boolean alreadyRented = contractRepository.findByRegistrationNumber("AB-123-CD").stream()
        .anyMatch(existing -> existing.occupiesVehicleDuring(period, today));
if (alreadyRented) {
    throw VehicleUnavailableException.alreadyRented("AB-123-CD");
}
```

C'est tout l'intérêt de l'objet-valeur 📦 `Period` : **il sait lui-même** dire s'il chevauche une
autre période. `Contract` ajoute ce que lui seul sait : un contrat annulé ou terminé n'occupe plus le
véhicule, et un contrat en retard l'occupe encore. La règle est écrite une seule fois, au bon endroit,
et se teste en une ligne.

**4e. Tout est bon : on crée le contrat.**

```java
Contract contract = new Contract(42L, "AB-123-CD", period);
```

Le constructeur de `Contract` lui donne son état initial : `ContractState.PENDING` (« en attente »).
Les dates sont déjà sûres : une `Period` dont la fin précède le début ne peut pas exister, son
constructeur la refuse.

**4f. On le sauvegarde.**

```java
return contractRepository.save(contract);
```

> **Rôle du Port IN** : dire ce que l'application sait faire. **Rôle du service** : dans quel ordre
> appliquer les règles. **Rôle du modèle** : porter les règles de chaque objet. **Rôle du Port OUT** :
> dire de quoi le domaine a besoin, sans dire comment l'obtenir.

#### Étape 5 — On sort de l'hexagone (Adapter OUT)

📦 **`ContractPersistenceAdapter`** (`adapter.out.persistence`) — l'**Adapter OUT**
📦 **`ContractPersistenceMapper`** (`adapter.out.persistence.mapper`) — le **Mapper**
📦 **`ContractEntity`** (`adapter.out.persistence.entity`) — l'**entité JPA**
📦 **`ContractJpaRepository`** (`adapter.out.persistence.repository`) — l'outil **Spring Data**

Quand le service appelle `contractRepository.save(...)`, il appelle **une interface**. Derrière,
Spring a branché `ContractPersistenceAdapter`, qui :

1. convertit le `Contract` du domaine en `ContractEntity` avec le mapper ;
2. appelle `contractJpaRepository.save(entity)` ;
3. Hibernate génère le SQL (`INSERT INTO contracts …`) et la base H2 l'exécute ;
4. reconvertit l'entité enregistrée en `Contract` du domaine et la renvoie au service.

Les lectures des étapes 4a, 4b et 4d ont suivi le même chemin dans l'autre sens : port → adapter →
JPA → base → mapper → objet du domaine.

> **Rôle de l'Adapter OUT** : réaliser un besoin du domaine avec une technologie précise. Changer de
> base de données, c'est écrire un autre Adapter OUT : le domaine ne bouge pas.

#### Étape 6 — La réponse remonte

`ContractService` renvoie le `Contract` au contrôleur, qui le convertit en 📦 `ContractResponse`
(DTO) avec `ContractRestMapper`. Le `DispatcherServlet` demande à Jackson de le transformer en JSON,
et Tomcat renvoie :

```
HTTP/1.1 201 Created

{ "id": 1, "customerId": 42, "registrationNumber": "AB-123-CD",
  "startDate": "2026-12-20", "endDate": "2026-12-27", "state": "PENDING" }
```

#### Et si une règle est violée ?

Imaginons que la Clio soit en panne (étape 4c) :

```
ContractService lève VehicleUnavailableException      ← le domaine dit « non », en Java pur
      │  l'exception remonte
      ▼
ContractController ne l'attrape pas
      │
      ▼
RestExceptionHandler (@RestControllerAdvice)           ← l'adapter décide comment l'annoncer
      │
      ▼
HTTP 409 Conflict  { "detail": "Le véhicule AB-123-CD est en panne : il ne peut pas être loué." }
```

Le domaine ne connaît pas les codes HTTP. Si la même erreur survenait dans le scheduler, elle serait
traitée autrement (un message dans les logs, par exemple), **sans rien changer au domaine**.

#### Le voyage en une image

```
 FRONT ──JSON──▶ DispatcherServlet ──▶ ContractRequest ──▶ ContractController ──▶ CreateContractUseCase
                 (Spring)              (DTO validé)        (Adapter IN)           (Port IN)
                                                                                       │
                                                       ┌───────────────────────────────┘
                                                       ▼
                                               ContractService  ◀── règles portées par
                                               (domaine)            Vehicle, Period, Contract
                                                       │
                           ┌───────────────────────────┼───────────────────────────┐
                           ▼                           ▼                           ▼
                  CustomerRepository          VehicleRepository          ContractRepository   (Ports OUT)
                           │                           │                           │
                           ▼                           ▼                           ▼
                  …PersistenceAdapter ──▶ Mapper ──▶ Entity ──▶ JpaRepository ──▶ H2      (Adapters OUT)
```

#### Qui répond à quelle question ?

| Brique | Elle répond à la question… |
|---|---|
| DTO (`ContractRequest`, `ContractResponse`) | Quelle forme a le JSON ? |
| Bean Validation | La saisie est-elle bien formée ? |
| Contrôleur (Adapter IN) | Quelle requête HTTP correspond à quel cas d'utilisation ? |
| Port IN (`CreateContractUseCase`) | Que sait faire l'application ? |
| Service (`ContractService`) | Dans quel ordre appliquer les règles ? |
| Modèle (`Vehicle`, `Period`, `Contract`) | Quelles sont les règles de chaque objet ? |
| Port OUT (`ContractRepository`) | De quoi le domaine a-t-il besoin ? |
| Adapter OUT + Mapper + Entity | Comment le stocker avec cette technologie ? |
| `RestExceptionHandler` | Comment annoncer une erreur métier en HTTP ? |

À aucun moment le domaine n'a su qu'il y avait du HTTP ou du JPA autour de lui.

### Et le front, où est-il dans l'hexagone ?

**Nulle part : il est dehors.** Le front d'administration (`location-auto-front/`, à côté de l'API)
est un **client** de l'API, au même titre que Postman ou une autre application. Il envoie du JSON en
HTTP et lit le JSON qu'on lui renvoie. C'est tout.

```
  [ front admin ]  ──HTTP/JSON──▶  ContractController ─▶ Port IN ─▶ domaine ─▶ …
   hors hexagone                    Adapter IN
```

Au restaurant, le front est **le client attablé** : il lit le menu et passe commande au serveur
(le contrôleur). Il ne va jamais en cuisine.

Deux conséquences :
- **aucune règle métier dans le front.** Il ne vérifie pas qu'un véhicule est en panne : il envoie
  la demande et affiche le refus de l'API (409). Sinon, la règle existerait deux fois, et un client
  qui passe par Postman la contournerait ;
- **changer de front ne touche pas l'API**, et inversement, tant que les URL et le JSON restent les
  mêmes. Ce « contrat » est décrit dans DECISIONS.md, ADR-016.

Le front est pensé pour la **soutenance** (ADR-017 et ADR-021). Il a trois espaces pour le jury :
1. **Nos choix** : la présentation, en quatre parties de quatre écrans, pour quinze minutes : le besoin et
   l'architecture, le trajet d'une requête, les design patterns, les tests (flèches gauche et droite du
   clavier pour avancer). Les boutons « Lancer en direct » démontrent ce qu'on vient d'affirmer. Qui dit quoi :
   voir `SOUTENANCE.md`.
2. **Démo guidée** : les scénarios préparés. Chaque lancement repart des données de départ.
3. **Manipulation libre** : on crée, on annule, on avance le temps soi-même. Idéal pour répondre à une
   question du jury (« et si je loue une voiture en panne ? »).

Et un espace **Pour le groupe**, qui n'est pas pour le jury : l'hexagone cliquable et ses explications,
pour comprendre avant de présenter.

Dans la démo et la manipulation, on retrouve :
- **Le voyage dans l'hexagone** (en manipulation libre, il est masqué : cliquer sur « Voir la dernière
  requête ») : à chaque action, le panneau de droite anime le parcours de la
  requête à travers nos classes, et montre où elle s'arrête. Un format invalide (`400`) s'arrête dans
  l'Adapter IN ; une règle métier (`409`, `404`) refuse dans le domaine ; une requête valide traverse
  tout. Cas particulier : une période impossible donne un `400`, mais c'est bien le domaine qui la refuse. C'est exactement l'exemple « réserver un véhicule » ci-dessus, en direct.
- **Le journal HTTP** : chaque échange, avec son JSON, rejouable sur le schéma.
- **Les scénarios** : une carte par règle du sujet. « Lancer les 10 scénarios dans l'ordre » les enchaîne toutes.
- **Le temps** : « Avancer d'un jour » puis « Lancer le scheduler » montre les règles liées au temps
  sans attendre (ADR-018). C'est possible parce que le domaine reçoit son horloge au lieu de lire la
  date système : **le temps est une dépendance extérieure**, comme la base.

Le front appelle toujours **la vraie API**. Si elle n'est pas démarrée, il l'affiche clairement :
bandeau rouge, tableaux vides, scénarios « Non vérifié ». **Un scénario « Conforme » prouve que l'API
Java a bien appliqué la règle**, et rien d'autre.

### Lancer le projet et le vérifier

1. Lancer `LocationAutoApiApplication` dans IntelliJ, ou `./mvnw spring-boot:run` (Java 21). L'API
   répond sur `http://localhost:8081/api/v1`.
2. Dans `location-auto-front`, lancer `python -m http.server 5500 --bind 127.0.0.1`, puis ouvrir `http://localhost:5500`.
3. Espace « Démo guidée », bouton « Lancer les 10 scénarios dans l'ordre ».

Les tests (`./mvnw test`) sont organisés comme l'hexagone :

| Tests | Ce qu'ils prouvent | Spring démarré ? |
|---|---|---|
| `PeriodTest`, `CustomerServiceTest`, `VehicleServiceTest`, `ContractServiceTest` | Les règles métier, avec de fausses implémentations des Ports OUT en mémoire (section 4.5) | Non |
| `ArchitectureTest` | Le sens des dépendances | Non |
| `ApiIntegrationTest` | Le trajet complet : HTTP → domaine → H2, et les codes de réponse | Oui |
| `LocationAutoApiApplicationTests` | L'application démarre sans le profil `demo`, et les outils de démonstration n'y sont pas | Oui |

Les règles de temps se testent sans attendre : le test donne au service une horloge arrêtée à la date
qu'il veut (`Clock.fixed`), puis une autre arrêtée au lendemain.

### Lire les logs

La console d'IntelliJ montre où une demande s'arrête. Pour un véhicule en panne :

```
Requête reçue : POST /api/v1/contracts
Refus du domaine : VehicleUnavailableException traduite en 409
Réponse envoyée : 409 (31 ms)
```

Il n'y a pas de ligne « Enregistrement en base » : l'Adapter OUT n'a rien enregistré. Pour une date
illisible, on lit « Refus avant le domaine ». Les logs sont dans les adapters, jamais dans le domaine
(ADR-022). Pour voir aussi les lectures, ajouter dans `application.properties` :
`logging.level.org.imt.locationautoapi=DEBUG`.

### Où mettre quoi ? (aide-mémoire)

| Je veux… | Je vais dans… |
|---|---|
| ajouter ou modifier une **règle métier** | `domain.model` (si la règle concerne un seul objet) ou `domain.service` (si elle en coordonne plusieurs) |
| ajouter une **fonctionnalité** (nouveau cas d'utilisation) | une interface dans `domain.port.in`, son implémentation dans `domain.service`, puis un point d'entrée dans un Adapter IN |
| exposer un **nouvel endpoint** | `adapter.in.rest` |
| ajouter un **nouveau point d'entrée** (batch, messages…) | un nouveau package `adapter.in.xxx` qui appelle les Ports IN existants |
| changer de **base de données** | `adapter.out.persistence` uniquement (et la configuration) |
| appeler un **service externe** | une interface dans `domain.port.out`, son implémentation dans un nouveau `adapter.out.xxx` |
| brancher un nouveau service ou adapter | `application` |

---

## 6. Les erreurs à éviter

- ❌ Mettre `@Entity`, `@Service`, `@Autowired` ou `@NotBlank` dans le package `domain`.
  ✅ Le domaine est en Java pur ; Spring assemble les objets depuis `application`.
- ❌ Écrire une règle métier dans un contrôleur (« si le véhicule est en panne, renvoyer 409 »).
  ✅ Le domaine décide (il lève une exception) ; le contrôleur traduit seulement en code HTTP.
- ❌ Renvoyer directement une entité JPA ou un objet du domaine dans le JSON.
  ✅ Passer par un DTO et un mapper : le format de l'API peut évoluer sans toucher au métier.
- ❌ Faire appeler un Adapter OUT par un Adapter IN (contrôleur → repository JPA).
  ✅ Toujours passer par un Port IN, donc par le domaine.

---

## 7. Avantages et coûts

**Avantages** : le métier est testable en quelques millisecondes sans Spring ; les règles sont
centralisées ; les technologies sont interchangeables ; ajouter un point d'entrée ou un fournisseur
ne touche pas au cœur.

**Coûts** : plus de classes (ports, mappers, DTO, entités séparées) qu'une application CRUD
classique. Ce surcoût vaut la peine quand les règles métier sont riches et amenées à évoluer — ce
qui est notre cas.

---

## 8. Questions fréquentes

### « Les deux s'appellent `Repository` : `CustomerRepository` doit-il hériter de `JpaRepository` ? »

**Non, jamais.** Il y a deux interfaces différentes, dans deux packages différents :

| Interface | Package | Rôle | Hérite de `JpaRepository` ? |
|---|---|---|---|
| `CustomerRepository` | `domain.port.out` | **Port OUT** : ce dont le domaine a besoin, avec ses mots et ses objets (`Customer`) | **Non** : ce serait une dépendance à Spring Data dans le domaine |
| `CustomerJpaRepository` | `adapter.out.persistence.repository` | Outil technique Spring Data, qui manipule des `CustomerEntity` | **Oui** |

`CustomerPersistenceAdapter` fait le lien : il **implémente** `CustomerRepository` (le port) en
**utilisant** `CustomerJpaRepository` (l'outil), et convertit les objets avec le mapper.

### « `FindCustomerUseCase` ressemble à un `findById` : pourquoi ne pas appeler le repository directement ? »

Parce que ce sont deux **ports différents**, qui regardent dans deux directions opposées (slide 42) :

| | Port IN (`FindCustomerUseCase`) | Port OUT (`CustomerRepository`) |
|---|---|---|
| Qui l'utilise ? | L'**extérieur** (contrôleur, batch…) | Le **domaine** |
| Que décrit-il ? | Ce que l'application **offre** | Ce dont le domaine **a besoin** |
| Qui l'implémente ? | Le domaine (`CustomerService`) | Un adapter (`CustomerPersistenceAdapter`) |

Si un contrôleur appelait directement le repository, il **contournerait le domaine** : la flèche
irait d'un Adapter IN vers un Adapter OUT, ce que l'hexagone interdit (section 6).

Et même pour une simple lecture, le cas d'utilisation fait plus qu'un `findById` :
- le repository répond « peut-être » (un `Optional` vide si le client n'existe pas) ; c'est le
  **domaine qui décide** que c'est une erreur métier et lève `CustomerNotFoundException` ;
- une lecture peut contenir des règles : par exemple, afficher « en retard » un contrat dont la
  date de fin est dépassée, même si le batch n'est pas encore passé ;
- si une règle s'ajoute demain (droits d'accès, filtres…), elle va dans le service, **sans toucher
  au contrôleur**.

Pour les actions, la différence est encore plus nette. `ReturnVehicleUseCase` (le client rend le
véhicule) doit terminer le contrat **et** remettre le véhicule disponible, sauf s'il est tombé en
panne entre-temps. C'est une règle métier qui touche plusieurs objets : aucune méthode de
repository ne fait ça.

Le revers : pour les lectures très simples, le service ne fait presque que transmettre l'appel. C'est
un coût assumé, pour garder **un seul chemin** pour toutes les demandes : Adapter IN → Port IN →
domaine → Port OUT → Adapter OUT.

### « Pourquoi une interface par cas d'utilisation, et pas une seule `CustomerUseCase` ? »

C'est le **principe de ségrégation des interfaces** (le « I » de SOLID) : chaque appelant ne dépend
que de ce qu'il utilise. `ContractScheduler` ne connaît que `StartDueContractsUseCase` et
`CheckLateContractsUseCase` ; il ne peut pas, même par erreur, créer une réservation. Le nom de l'interface dit aussi
exactement ce que l'application sait faire. Les implémentations, elles, restent regroupées par
notion (`ContractService` implémente tous les cas d'utilisation des contrats). Voir DECISIONS.md,
ADR-012.

### Quiz : 20 questions pour vérifier sa compréhension

Essaie de répondre avant de lire la réponse. Les questions 1 à 12 sont des QCM (une seule bonne
réponse), les questions 13 à 20 sont ouvertes.

#### Q1. Dans l'architecture hexagonale, quel est le rôle du Domain ?

- A. Contenir les contrôleurs REST et les entités JPA
- B. Contenir les règles métier, indépendamment de toute technique
- C. Assembler les composants au démarrage de l'application
- D. Convertir les DTO en entités

**Réponse : B.** Le domaine est le cœur de l'hexagone (cours, slide 41). Il est indépendant de la
technique, il contient la logique fonctionnelle et il est testable isolément. A décrit des adapters,
C la Composition Root (`application`), D un mapper.

#### Q2. Un Port OUT, c'est :

- A. Une classe qui accède à la base de données
- B. Une interface définie par le domaine pour exprimer un besoin vis-à-vis de l'extérieur
- C. Une interface qui décrit ce que l'application sait faire
- D. Un endpoint REST qui renvoie des données

**Réponse : B.** Piège classique : A décrit un **Adapter OUT**, pas un Port OUT.
- Le **port** est la **prise** : une **interface**, sans code, écrite par le domaine (« j'ai besoin
  d'enregistrer un contrat »).
- L'**adapter** est l'**adaptateur** : une **classe** qui fait le travail technique (« j'enregistre
  avec JPA dans H2 »).

Le domaine dit **quoi**, l'adapter dit **comment**. C décrit un Port IN (le menu du restaurant).

#### Q3. Dans notre projet, quelle classe implémente l'interface `ContractRepository` ?

- A. `ContractJpaRepository`
- B. `ContractService`
- C. `ContractPersistenceAdapter`
- D. `ContractController`

**Réponse : C.** Le service **utilise** le Port OUT `ContractRepository` ; c'est l'Adapter OUT qui
l'**implémente**, en s'appuyant sur `ContractJpaRepository`.

La réponse B vient souvent de l'habitude de l'**architecture en couches**, très répandue en
entreprise. Comparaison :

| | Architecture en couches classique | Notre architecture hexagonale |
|---|---|---|
| Interface du repository | `ContractRepository extends JpaRepository` | `ContractRepository` (Port OUT), **sans** JPA |
| Qui l'implémente ? | Spring Data, automatiquement | `ContractPersistenceAdapter`, qui utilise `ContractJpaRepository` |
| Ce que le service implémente | Souvent une interface de service (`ContractServiceImpl implements ContractService`) | Les **Ports IN** (`ContractService implements CreateContractUseCase…`) |
| Le métier dépend-il de JPA ? | Oui, à travers le repository | Non |

#### Q4. Laquelle de ces classes a le droit d'importer `org.springframework…` ?

- A. `Vehicle`
- B. `ContractService`
- C. `CreateContractUseCase`
- D. `CustomerController`

**Réponse : D.** `Vehicle` (modèle), `ContractService` (service) et `CreateContractUseCase` (Port IN)
sont dans `domain`, donc en Java pur. `CustomerController` est un Adapter IN : parler la langue de
Spring Web (`@RestController`, `@PostMapping`) est sa raison d'être.

**Astuce :** regarde le package. `domain.*` signifie aucun framework ; `adapter.*` ou `application`
signifie que les frameworks sont autorisés.

#### Q5. À l'exécution, `ContractService` enregistre un contrat en passant par `ContractPersistenceAdapter`. Dans le code, qu'est-ce qui est vrai ?

- A. `ContractService` importe `ContractPersistenceAdapter`
- B. `ContractPersistenceAdapter` importe l'interface `ContractRepository` du domaine
- C. Les deux classes s'importent mutuellement
- D. Aucune ne connaît l'autre, ni aucune interface : Spring relie tout par magie

**Réponse : B.** C'est l'**inversion de dépendance** (section 4) :
- **à l'exécution**, le service appelle l'adapter (service → adapter) ;
- **dans le code**, l'adapter écrit `implements ContractRepository` : c'est lui qui importe le
  domaine (adapter → domaine).

`ContractService` ne connaît que l'interface ; il ignore que `ContractPersistenceAdapter` existe.
Spring ne fait pas de magie : il branche l'adapter **parce qu'il implémente l'interface** que le
service demande dans son constructeur.

#### Q6. Un client envoie `"startDate": "abc"`. Que se passe-t-il ?

- A. Le domaine refuse avec un 409
- B. La requête est rejetée par l'Adapter IN avec un 400, avant d'atteindre le domaine
- C. La base de données refuse avec un 500
- D. `RestExceptionHandler` répond 404

**Réponse : B.** Précisément, c'est **Jackson** qui échoue à convertir `"abc"` en date, avant même
Bean Validation ; Spring répond **400 Bad Request**. Bean Validation, lui, rejette un JSON *bien
formé mais incorrect* (date manquante, date de naissance dans le futur…), avec un 400 aussi. Dans les
deux cas : **une erreur de format s'arrête dans l'Adapter IN, le domaine n'est jamais dérangé**.

Pourquoi pas D ? `RestExceptionHandler` traduit les **exceptions métier** : `CustomerNotFoundException`
devient un **404** (ressource introuvable), `VehicleUnavailableException` un **409** (conflit avec
l'état actuel). Une date mal écrite n'est ni introuvable ni en conflit : c'est une requête **mal
formée**, donc un 400.

#### Q7. Un client tente de louer un véhicule en panne. Où cette règle est-elle vérifiée ?

- A. Dans `ContractController`
- B. Dans le domaine (`Vehicle` / `ContractService`)
- C. Dans `ContractJpaRepository`, avec une requête SQL
- D. Dans Bean Validation, avec une annotation sur le DTO

**Réponse : B.** C'est une règle **métier**, donc elle vit dans le domaine : `Vehicle` sait s'il est
en panne (grâce à son `VehicleState`), `ContractService` pose la question au moment de créer le
contrat. Si la règle était dans le contrôleur, le scheduler ou tout autre point d'entrée pourrait la
contourner.

#### Q8. Quel servlet unique de Spring MVC reçoit toutes les requêtes et les distribue au bon contrôleur ?

- A. `ContractController`
- B. `RestExceptionHandler`
- C. `DispatcherServlet`
- D. `LocationAutoApiApplication`

**Réponse : C.** C'est le pattern **Front Controller** (M. Fowler) : un point d'entrée unique.
Comment il fonctionne :
1. **Au démarrage**, Spring lit les `@GetMapping`, `@PostMapping`… de tous les `@RestController` et
   construit une table de correspondance : « `POST /api/v1/contracts` → `ContractController.create` »
   (c'est le rôle du `RequestMappingHandlerMapping`).
2. **À chaque requête**, il cherche la méthode correspondante dans cette table (sinon : 404).
3. Il prépare les arguments : Jackson pour `@RequestBody`, extraction de l'URL pour `@PathVariable`,
   Bean Validation pour `@Valid`.
4. Il appelle la méthode (par réflexion Java), puis convertit ce qu'elle renvoie en JSON.
5. Si une exception sort, il la confie à qui sait la traiter, par exemple notre
   `@RestControllerAdvice`.

#### Q9. Pourquoi `ContractScheduler` est-il rangé dans `adapter.in` ?

- A. Parce qu'il écrit en base de données
- B. Parce qu'il déclenche des cas d'utilisation depuis l'extérieur du domaine, comme un contrôleur
- C. Parce qu'il contient les règles de retard
- D. Parce que Spring impose ce package pour les tâches planifiées

**Réponse : B.** Un Adapter IN est **tout ce qui fait entrer une demande dans le domaine** : un humain
via HTTP ou une horloge qui sonne régulièrement, peu importe. `ContractScheduler` appelle des Ports IN
(`StartDueContractsUseCase`, `CheckLateContractsUseCase`) exactement comme un contrôleur. Les règles
de retard, elles, sont dans le domaine.

#### Q10. Pourquoi la dépendance H2 est-elle déclarée avec le scope `runtime` ?

- A. Pour que l'application démarre plus vite
- B. Pour que notre code ne puisse pas importer de classe H2, et qu'on puisse changer de base sans modifier le Java
- C. Parce que H2 n'est utilisé que dans les tests
- D. Parce que Spring Boot l'exige pour toutes les bases

**Réponse : B.** Avec `runtime`, H2 est présent quand l'application tourne mais **absent à la
compilation** : un `import org.h2…` ne compilerait pas. On parle à la base uniquement via JPA ; passer
à PostgreSQL revient à changer une dépendance et une ligne de configuration (DECISIONS.md, ADR-004).

#### Q11. Quel est le rôle de `DomainConfiguration` (package `application`) ?

- A. Contenir les règles métier communes à tous les services
- B. Déclarer les services du domaine comme beans Spring et leur injecter les Adapters OUT
- C. Créer les tables de la base de données
- D. Valider les requêtes entrantes

**Réponse : B.** `application` est la **Composition Root** (slide 46) : un **tableau de branchement**,
sans aucune logique métier. Elle dit à Spring : « crée un `ContractService` et donne-lui le
`ContractPersistenceAdapter` comme `ContractRepository` ». Dans l'image du restaurant, c'est le gérant
qui choisit le fournisseur à l'ouverture : il ne cuisine pas.

#### Q12. On décide de remplacer H2 par MongoDB. Quels packages doivent être modifiés ?

- A. `domain.model` et `domain.service`
- B. `adapter.out.persistence` (et la configuration) uniquement
- C. `adapter.in.rest` et `adapter.out.persistence`
- D. Tous les packages

**Réponse : B.** Pose-toi la question : « **qui sait que les données sont dans H2 ?** » Seulement
`adapter.out.persistence`. Le contrôleur REST parle au domaine, jamais à la base : il ne voit aucune
différence. C'est la promesse de la slide 44 : changer de technologie sans impacter le métier.

#### Q13. Quelle est la différence entre un Port IN et un Port OUT ? Donne un exemple de chacun.

**Réponse.** L'intuition « IN = la requête qui arrive, OUT = la réponse qui repart » est **fausse** :
la réponse repart par le **même** chemin que la requête (le Port IN renvoie un résultat). La
différence porte sur **qui appelle qui** :

| | Port IN | Port OUT |
|---|---|---|
| Décrit | Ce que l'application **sait faire** | Ce dont le domaine **a besoin** |
| Appelé par | L'extérieur (Adapter IN) | Le domaine, **pendant** le traitement |
| Implémenté par | Le domaine (service) | Un Adapter OUT |
| Exemple | `CreateContractUseCase` | `ContractRepository` |
| Au restaurant | Le **menu** | La **liste de courses** |

#### Q14. Pourquoi `CustomerRepository` (dans `domain.port.out`) ne doit-il jamais faire `extends JpaRepository` ? Que se passerait-il si on le faisait ?

**Réponse.** `CustomerRepository` fait partie du **domaine**. S'il héritait de `JpaRepository` :
1. le domaine **importerait Spring Data** : la règle de dépendance serait cassée ;
2. il manipulerait des objets **JPA** (`JpaRepository<CustomerEntity, Long>`), donc la forme des tables
   entrerait dans le métier ;
3. concrètement : impossible de passer à MongoDB sans modifier le domaine, et pour tester
   `CustomerService` il faudrait une vraie base, ou implémenter à la main la trentaine de méthodes de
   `JpaRepository` dans un faux repository.

C'est `CustomerJpaRepository` (`adapter.out.persistence.repository`) qui hérite de `JpaRepository`.

#### Q15. Pourquoi a-t-on à la fois un `Contract` et un `ContractEntity` ? Donne un avantage et un inconvénient.

**Réponse.** Attention : `Contract` **n'est pas un DTO**. Un contrat a **trois** représentations, une
par zone de l'hexagone :

| Objet | Zone | Ce qu'il représente |
|---|---|---|
| `ContractRequest` / `ContractResponse` | Adapter IN | La forme du **JSON** (le DTO) |
| `Contract` | Domaine | Le contrat **métier**, avec ses **règles** |
| `ContractEntity` | Adapter OUT | La forme de la **table** en base (`@Entity`) |

- **Avantage** : le domaine garde ses règles et son vocabulaire, sans les contraintes de JPA
  (constructeur vide obligatoire, setters…). Si la table change, le domaine ne bouge pas.
- **Inconvénient** : plus de classes, et un mapper à écrire et à maintenir entre chaque
  représentation.

#### Q16. Pour afficher un contrat, pourquoi le contrôleur ne doit-il pas appeler directement `ContractJpaRepository` ?

**Réponse.** On aurait **Adapter IN → Adapter OUT** : le domaine serait contourné.
- Les règles liées à la lecture seraient ignorées (un contrat introuvable doit devenir une
  `ContractNotFoundException`, traduite en 404).
- Le contrôleur dépendrait de JPA : changer de base casserait l'API REST.
- Il y aurait **deux chemins** vers les données : une règle ajoutée plus tard dans le service ne
  s'appliquerait qu'à l'un des deux.

Voir aussi la question « `FindCustomerUseCase` ressemble à un `findById` » plus haut, et
DECISIONS.md, ADR-012.

#### Q17. Le métier ajoute la règle « un client de moins de 21 ans ne peut pas louer de Tesla ». Où l'écris-tu ? Les adapters sont-ils modifiés ?

**Réponse.** C'est une règle métier, donc elle va **dans le domaine**, et surtout **pas** dans
`DomainConfiguration`, qui ne contient jamais de logique.
- `Customer` sait calculer son âge à une date donnée.
- `Vehicle` porte une **catégorie** (par exemple `PREMIUM`) plutôt qu'un test sur le nom « Tesla » :
  la règle survit ainsi à l'arrivée d'un nouveau modèle.
- `ContractService` vérifie les deux au moment de créer le contrat, et lève une exception métier.

Les adapters ne changent qu'à la marge, **sans y écrire de règle** : `RestExceptionHandler` traduit la
nouvelle exception en 409, et la catégorie du véhicule apparaît dans l'entité, le DTO et `data.sql`.

#### Q18. Pourquoi commence-t-on par coder le domaine plutôt que les contrôleurs ou la base ?

**Réponse.**
- C'est le **cœur de valeur** : les règles métier du sujet.
- **Tout dépend de lui** : les adapters implémentent ses ports et manipulent ses objets. Les écrire en
  premier, ce serait construire sur du vide.
- Il se **teste sans Spring** : on valide les règles vite et à moindre coût.
- On évite que la forme des tables ou du JSON dicte le modèle métier.

Voir DECISIONS.md, ADR-010.

#### Q19. Comment tester la règle « un véhicule ne peut pas être loué deux fois sur la même période » sans démarrer Spring ni base de données ?

**Réponse.** D'abord, vérifier l'**état** du véhicule ne suffit pas : `AVAILABLE` décrit
**aujourd'hui**, alors qu'une réservation porte sur une **période future**. La Clio peut être
`AVAILABLE` ce matin et déjà réservée du 20 au 27. La règle porte sur le **chevauchement des
périodes**.

Le test :
1. créer un faux repository en mémoire (`InMemoryContractRepository`, une simple `Map`, voir
   section 4.5) contenant déjà un contrat sur `AB-123-CD` du 20 au 27 ;
2. créer `new ContractService(fauxRepository, …)` à la main, sans Spring ;
3. demander une réservation du 22 au 25 sur `AB-123-CD` ;
4. vérifier que `VehicleUnavailableException` est levée.

On peut aussi tester `Period.overlaps()` seul, en une ligne. Tout cela n'est possible que parce que le
service dépend d'une **interface** (le Port OUT) : l'inversion de dépendance rend le test facile.

#### Q20. Le fichier `data.sql` contourne les règles métier. Pourquoi l'a-t-on accepté, et quel risque cela crée-t-il ?

**Réponse.**
- **Pourquoi** : avoir dès le démarrage des données dans tous les états, pour démontrer
  l'application. Passer par les Ports IN aurait été plus « pur », mais les règles elles-mêmes
  empêcheraient de créer directement un contrat terminé ou en retard sans simuler le passage du temps.
- **Risque** : aucune règle ne vérifie ces données. On peut écrire, sans aucune erreur, deux contrats
  actifs qui se chevauchent sur le même véhicule, ou un véhicule `RENTED` sans contrat en cours. Il faut
  donc écrire ce fichier avec rigueur.

Voir DECISIONS.md, ADR-014.

---

## 9. Les design patterns dans notre projet

Le cours (slides 49 à 68) définit un design pattern comme une façon **connue, testée et approuvée** de
résoudre un problème qui revient souvent. Le livre du « Gang of Four » (1994 ; le cours indique 1999) les range en trois familles :

| Famille | Ce qu'elle règle | Exemples du cours |
|---|---|---|
| **Création** | Comment fabriquer les objets | Singleton, Builder, Factory, Abstract Factory, Prototype |
| **Structure** | Comment assembler les classes | Adapter, Decorator, Composite, Facade, Proxy |
| **Comportement** | Comment les objets communiquent | Chain of Responsibility, Memento, Strategy, Template Method, State, Observer |

**La bonne démarche** : partir d'un problème et chercher le pattern qui le résout. La mauvaise : partir du
catalogue et placer le plus de patterns possible. Un pattern sans problème ajoute des classes pour rien.

### 9.1 Adapter (structure)

**Le problème.** Spring Data nous fournit `ContractJpaRepository`, qui sait lire et écrire dans la base.
Mais il ne connaît pas notre interface `ContractRepository`, et il manipule des `ContractEntity`, pas des
`Contract`.

**La solution.** Une classe qui implémente **notre** interface et **délègue** à la bibliothèque, en
traduisant au passage. C'est exactement la définition du cours (slide 60) : « rendre compatible un objet
avec une interface qu'il n'implémente pas lui-même ».

```mermaid
classDiagram
    direction LR
    class ContractRepository {
        <<interface>>
        save(Contract)
        findByState(ContractState)
    }
    class ContractJpaRepository {
        <<Spring Data>>
    }
    ContractService --> ContractRepository : utilise
    ContractRepository <|.. ContractPersistenceAdapter : implémente
    ContractPersistenceAdapter --> ContractJpaRepository : délègue
```

```java
public Contract save(Contract contract) {
    return mapper.toDomain(contractJpaRepository.save(mapper.toEntity(contract)));
}
```

**Le lien avec l'hexagone.** Ce n'est pas un hasard si on parle d'« Adapter OUT » : l'architecture
hexagonale applique ce pattern à toutes les frontières de l'application.

### 9.2 Factory (création) et Strategy (comportement) : l'horloge

**Le problème.** `ContractService` a besoin de la date du jour. Mais il en faut trois versions :

| Contexte | Horloge | D'où elle vient |
|---|---|---|
| Production | L'heure réelle | `Clock.systemDefaultZone()`, créée par `DomainConfiguration` |
| Démonstration | Une heure qu'on peut avancer | `DemoClock`, active avec le profil `demo` |
| Tests | Une heure figée | `Clock.fixed(…)`, créée par le test |

**Strategy** (slide 67) : le service reçoit une `Clock` et l'utilise sans savoir laquelle. Les trois
versions sont **interchangeables** : on change le comportement sans toucher au service.

```java
LocalDate today = LocalDate.now(clock);
```

**Factory** (slide 55) : « produire un objet dépendant du contexte d'exécution », avec une signature
commune. Ici, le contexte est le profil Spring, et la signature commune est la classe abstraite `Clock`.

```java
@Bean
@Profile("!demo")
Clock systemClock() {
    return Clock.systemDefaultZone();
}
```

```mermaid
classDiagram
    direction LR
    class Clock {
        <<abstract>>
        instant()
    }
    ContractService --> Clock : utilise
    Clock <|-- SystemClock : production
    Clock <|-- DemoClock : démonstration
    Clock <|-- FixedClock : tests
```

`SystemClock` et `FixedClock` sont les classes cachées derrière `Clock.systemDefaultZone()` et
`Clock.fixed(…)`. Seule `DemoClock` est écrite par nous.

**Retenir la différence.** Factory **choisit et crée**, une fois, au démarrage. Strategy, c'est le service
qui **utilise** l'objet reçu sans connaître sa classe.

### 9.3 Template Method et Chain of Responsibility (comportement) : le filtre de logs

**Le problème.** Écrire chaque requête reçue et chaque réponse dans les logs, sans modifier les trois
contrôleurs.

**Template Method** (slide 68) : une classe abstraite fixe le déroulé, les sous-classes remplissent les
étapes. Spring fournit `OncePerRequestFilter` : sa méthode `doFilter` (le déroulé) garantit qu'une requête
n'est filtrée qu'une fois, puis appelle nos deux étapes, `shouldNotFilter` et `doFilterInternal`.

**Chain of Responsibility** (slide 65) : chaque maillon traite la requête, puis la passe au suivant sans
le connaître. C'est `chain.doFilter(request, response)`.

```java
protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) {
    LOGGER.info("Requête reçue : …");
    chain.doFilter(request, response);
    LOGGER.info("Réponse envoyée : …");
}
```

```mermaid
flowchart LR
    R["Requête"] --> F1["Filtres de Spring"] --> F2["RequestLoggingFilter"] --> CT["ContractController"]
```

### 9.4 Proxy (structure) : la transaction

**Le problème.** Déclarer une panne modifie un véhicule et plusieurs contrats : tout doit réussir ou
échouer ensemble (ADR-019).

**La solution.** `@Transactional` sur le contrôleur. Au démarrage, Spring ne donne pas le vrai contrôleur
au reste de l'application, mais un **proxy** : un objet de même type, placé devant lui (slide 63). À chaque
appel, le proxy ouvre la transaction, appelle le vrai contrôleur, puis valide ou annule.

```mermaid
sequenceDiagram
    participant Sp as Spring MVC
    participant P as Proxy du contrôleur
    participant C as ContractController
    Sp->>P: create(request)
    P->>P: ouvrir la transaction
    P->>C: create(request)
    C-->>P: réponse
    P->>P: valider, ou annuler si exception
    P-->>Sp: réponse
```

### 9.5 Singleton (création) : les beans Spring

Spring ne crée **qu'un seul** `ContractService` pour toute l'application, et le donne à tous ceux qui en
ont besoin. C'est l'intention du Singleton (slide 53).

La différence avec le Singleton classique : pas de constructeur privé ni de méthode `getInstance()`. C'est
Spring qui garantit l'unicité. Avantage : dans les tests, on crée autant de services que l'on veut avec un
simple `new`, ce qu'un Singleton classique empêcherait.

### 9.6 Les patterns écartés

| Pattern | Pourquoi pas | Quand y passer |
|---|---|---|
| **State** | Une classe par état : cinq classes pour cinq états aux transitions simples. Une méthode par action (`start`, `cancel`, `markLate`…), qui vérifie l'état, suffit. | Si chaque état avait des comportements très différents |
| **Builder** | Nos objets sont des records ou des classes simples, qui se construisent en une ligne | Si un objet avait beaucoup de champs facultatifs |
| **Observer** | Les contrats écouteraient le véhicule. Nous voulons une annulation immédiate, dans la même transaction | Avec une architecture événementielle, pour prévenir d'autres systèmes |
| **Decorator** | Pas besoin d'enrichir une classe existante | Pour ajouter un cache devant un adapter, comme dans l'exemple du cours |

Voir DECISIONS.md, ADR-023.

---

## 10. Les tests : pourquoi et comment

### 10.1 Pourquoi

Le cours (slide 70) donne trois raisons, qui s'appliquent toutes à notre sujet :

- **la non-régression** : le métier annonce que les règles vont changer. Après chaque modification, les
  39 tests vérifient qu'aucune autre règle n'est cassée ;
- **la sérénité** : on peut restructurer le code sans crainte ;
- **les cas limites** : une location qui finit le 27 et une autre qui commence le 27, un retard constaté
  le lendemain… Difficiles à vérifier à la main, faciles à écrire en test.

### 10.2 La pyramide des tests

Beaucoup de tests rapides en bas, peu de tests lents en haut :

```mermaid
flowchart TB
    I["11 tests d'intégration<br/>Spring, H2, HTTP : quelques secondes"]
    A["3 tests d'architecture<br/>lecture des imports"]
    U["25 tests unitaires<br/>domaine seul, sans Spring : une fraction de seconde"]
    I --- A --- U
```

| Niveau | Classes | Ce qu'ils prouvent |
|---|---|---|
| Unitaire | `PeriodTest`, `ContractServiceTest`, `CustomerServiceTest`, `VehicleServiceTest` | Les règles du métier |
| Architecture | `ArchitectureTest` | Le sens des dépendances |
| Intégration | `ApiIntegrationTest`, `LocationAutoApiApplicationTests` | Le trajet complet et les codes HTTP |

### 10.3 Un test unitaire : une seule chose, trois sortes de cas

Un test unitaire vérifie **une seule** fonction (slide 71). Il est rangé dans `src/test/java`, **dans le
même package** que la classe testée. Il couvre trois sortes de cas :

| Cas | Dans `PeriodTest` (période du 20 au 27 décembre) |
|---|---|
| **Nominal** | `overlapsWhenPeriodsShareSeveralDays` : plusieurs jours en commun, chevauchement |
| **Limite** | `overlapsWhenPeriodsShareOnlyOneDay` : le 27 et le 27 se chevauchent ; `doesNotOverlapWhenPeriodsFollowEachOther` : le 27 et le 28, non |
| **Exception** | `refusesAnEndBeforeTheStart` : une fin avant le début lève `InvalidPeriodException` |

Chaque test suit la même forme : **préparer** les données, **agir**, **vérifier** le résultat.

```java
@Test
void overlapsWhenPeriodsShareOnlyOneDay() {
    assertTrue(reference.overlaps(december(27, 30)));
}
```

Nous nommons les tests par la règle vérifiée (`refusesAnOverlappingPeriod`) plutôt que par la forme du cas
(`acceptNominalTest`) : on lit la règle sans ouvrir le code.

### 10.4 Isoler le métier : le faux repository et l'horloge fixe

`ContractService` a besoin d'un `ContractRepository`. Pour le tester **seul**, on lui donne une fausse
implémentation, écrite à la main, qui range les contrats dans une `Map`. Le cours appelle cela un **mock**
(slide 72) : un objet qui se fait passer pour un autre.

```mermaid
classDiagram
    direction LR
    class ContractRepository {
        <<interface>>
    }
    ContractService --> ContractRepository : utilise
    ContractRepository <|.. ContractPersistenceAdapter : en production, H2
    ContractRepository <|.. InMemoryContractRepository : dans les tests, une Map
```

Le temps, lui, est figé avec `Clock.fixed`. Pour tester un retard, le test crée le service aujourd'hui,
puis demain :

```java
private ContractService serviceOn(LocalDate date) {
    Clock clock = Clock.fixed(date.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    return new ContractService(contracts, customers, vehicles, clock);
}
```

**C'est l'architecture qui rend cela possible** : le service ne dépend que d'interfaces (le Port OUT et
`Clock`). Dans une architecture où le service appelle directement `JpaRepository`, il faudrait une base.

**Pourquoi pas Mockito ?** Mockito sert surtout à programmer des réponses et à vérifier qu'une méthode a
été appelée. Nos tests vérifient plutôt le **résultat** : l'état du contrat après l'action. Un faux
repository est plus lisible, et le même sert à tous les tests du service.

### 10.5 Les tests d'intégration

Ils testent un **processus complet** (slide 73) : Spring démarre, une vraie requête HTTP est envoyée par
`MockMvc`, et la base H2 est réellement utilisée. Le cours conseille d'y « mocker » les producteurs : H2
joue ce rôle, puisque c'est une base en mémoire, recréée à chaque lancement. Les tests ne dépendent donc
d'aucune base externe et se rejouent à l'infini.

Ils sont **peu nombreux**, car plus lents : ils vérifient le trajet et les codes de réponse, pas chaque
règle, déjà couverte par les tests unitaires.

Voir DECISIONS.md, ADR-024.

---

## 11. REST : pourquoi et comment

### 11.1 REST, une architecture différente de l'hexagone ?

Le cours range REST parmi les architectures (slides 10 à 17), comme l'hexagonale. Elles ne répondent
pourtant pas à la même question :

- **REST** dit comment une application est **appelée de l'extérieur** : par HTTP, avec des adresses et
  des verbes ;
- **l'hexagonale** dit comment l'application est **organisée à l'intérieur**.

On n'a donc pas à choisir entre les deux. Chez nous, REST est **la forme de notre Adapter IN** : les
contrôleurs de `adapter.in.rest`. Demain, une autre entrée (un planificateur, une file de messages, MCP)
appellerait les mêmes Ports IN, sans rien changer au métier.

```mermaid
flowchart LR
    F["Front, Postman,<br/>autre application"] -- "HTTP + JSON<br/>(REST)" --> C["Contrôleurs<br/>Adapter IN"]
    P["Planificateur"] --> U
    C --> U["Ports IN"] --> D["Domaine"]
```

### 11.2 Pourquoi REST

- **Simple à intégrer** (slide 17) : il ne demande que HTTP et JSON. Le front, Postman ou une autre
  application peuvent nous appeler sans connaître Java.
- **Standard** : les codes de réponse (201, 404, 409…) ont un sens connu de tous. Un développeur qui
  découvre l'API comprend la réponse sans lire notre code.
- **Sans état** : chaque requête contient tout ce qu'il faut. Le serveur ne garde rien entre deux appels.
- **Écarté** : un autre style d'appel, comme GraphQL ou gRPC, n'était pas demandé et aurait ajouté une
  technologie à apprendre, pour un front qui n'a besoin que de quelques adresses.

### 11.3 Comment : les cinq règles du cours

| Règle (slide 11) | Chez nous | Respectée ? |
|---|---|---|
| 1. L'URI identifie la ressource | `/api/v1/contracts/4`, `/api/v1/vehicles/AA-111-AA` | Oui |
| 2. Le verbe HTTP identifie l'opération | `GET` lit, `POST` crée | Oui, avec un écart assumé (ci-dessous) |
| 3. La réponse HTTP représente la ressource | Du JSON, et un code : 200, 201, 400, 404, 409 | Oui |
| 4. Les liens relient les ressources | Pas de liens dans les réponses | Non |
| 5. Un paramètre comme jeton d'authentification | Pas d'authentification | Non : limite connue |

**L'écart assumé (règle 2).** Annuler un contrat, rendre un véhicule ou déclarer une panne ne sont pas des
modifications de champ, mais des **actions métier**. Nous écrivons donc `POST /contracts/4/cancel`, et non
`PATCH /contracts/4` avec `{"state": "CANCELLED"}`. Avec `PATCH`, l'appelant pourrait demander n'importe
quel état, par exemple faire revenir un contrat terminé en attente. Voir ADR-016.

**Pas de `PUT` ni de `DELETE`.** Le sujet ne demande ni de modifier un client ou un véhicule, ni d'en
supprimer. On ne crée pas une route sans besoin.

### 11.4 Le modèle de maturité de Richardson

Le cours le cite (slide 15). Il mesure à quel point une API utilise HTTP :

```mermaid
flowchart BT
    N0["Niveau 0 : HTTP comme simple tuyau<br/>une seule adresse pour tout"]
    N1["Niveau 1 : des ressources<br/>une adresse par notion"]
    N2["Niveau 2 : des verbes et des codes HTTP<br/>c'est notre niveau"]
    N3["Niveau 3 : des liens entre ressources<br/>HATEOAS"]
    N0 --> N1 --> N2 --> N3
```

Nous sommes au **niveau 2**, celui de la plupart des API. Le niveau 3 ajouterait dans chaque réponse des
liens vers les actions possibles, par exemple un lien « annuler » seulement si le contrat est en attente.
Notre front connaît déjà les adresses : ces liens ne lui apporteraient rien aujourd'hui.

### 11.5 Ce qui se passe pour un appel

```mermaid
sequenceDiagram
    participant F as Front
    participant C as ContractController
    participant H as RestExceptionHandler
    F->>C: POST /api/v1/contracts {"customerId": 2, ...}
    alt accepté
        C-->>F: 201 Created + le contrat en JSON
    else refusé par le domaine
        C->>H: VehicleUnavailableException
        H-->>F: 409 Conflict + ProblemDetail (title, detail, code)
    end
```

Les erreurs suivent le format standard *Problem Details* (RFC 9457), que Spring produit tout seul : un
client sait les lire sans connaître notre API.

---

## Pour aller plus loin

- Cours *Architecture logicielle* (E. Waguet), slides 39 à 48 : l'architecture hexagonale ; slides 49
  à 68 : les design patterns ; slides 69 à 74 : les tests ; slides 10 à 17 : REST.
- R. Fielding, *Architectural Styles and the Design of Network-based Software Architectures* (2000) — la
  thèse qui définit REST.
- L. Richardson, modèle de maturité REST (2008), présenté par M. Fowler dans *Richardson Maturity Model*.
- E. Gamma, R. Helm, R. Johnson, J. Vlissides, *Design Patterns* (1994) — le livre du « Gang of Four ».
- A. Cockburn, *Hexagonal Architecture* (2005) — l'article fondateur.
- R. C. Martin, *Clean Architecture* (2017) — la règle de dépendance.
- E. Evans, *Domain-Driven Design* (2003) — le langage métier au cœur du code.
- M. Fowler, *Patterns of Enterprise Application Architecture* (2002) — le pattern Front Controller,
  appliqué par le `DispatcherServlet` de Spring.
- T. Hombergs, *Get Your Hands Dirty on Clean Architecture* (2019) — une mise en pratique de
  l'architecture hexagonale en Java et Spring, avec la convention de nommage `XxxUseCase`.
