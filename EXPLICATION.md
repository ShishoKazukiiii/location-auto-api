# Comprendre l'architecture du projet : hexagone, patterns, tests et REST

Ce document s'adresse aux développeurs qui rejoignent le projet **location-auto-api**.
Il explique chaque notion en général, puis comment elle est appliquée dans ce projet.

| Sections | Thème |
|---|---|
| [1](#1-le-problème-à-résoudre) à [4](#4-la-règle-de-dépendance-le-point-le-plus-important) | L'architecture hexagonale : le problème, l'idée, les briques, la règle de dépendance |
| [5](#5-dans-notre-projet) à [8](#8-questions-fréquentes) | Son application chez nous, les erreurs à éviter, les avantages et les coûts, les questions fréquentes |
| [9](#9-les-design-patterns-dans-notre-projet) | Les design patterns : ceux que nous utilisons, et ceux que nous avons écartés |
| [10](#10-les-tests--pourquoi-et-comment) | Les tests : pourquoi et comment |
| [11](#11-rest-et-restful--pourquoi-et-comment) | REST et RESTful : pourquoi et comment |
| [12](#12-lévénementiel--pourquoi-et-comment) | L'événementiel : pourquoi et comment |
| [13](#13-tous-nos-choix-en-un-coup-dœil--pourquoi-et-comment) | Tous nos choix, en un coup d'œil : pourquoi et comment |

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
│   ├── event
│   │   ├── ContractEvent               (interface scellée : ce que tout événement contient)
│   │   └── ContractConfirmedEvent, ContractLateEvent, ContractCancelledEvent (records : des faits du métier)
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
│   │       └── CustomerRepository, VehicleRepository, ContractRepository,
│   │           ContractEventPublisher
│   └── service
│       └── CustomerService, VehicleService, ContractService
├── adapter
│   ├── in
│   │   ├── event
│   │   │   └── CustomerNotificationListener, AsyncConfiguration
│   │   ├── rest
│   │   │   ├── CustomerController, VehicleController, ContractController, ApiPaths
│   │   │   ├── RestExceptionHandler, CorsConfiguration, RequestLoggingFilter, ApiTokenFilter
│   │   │   ├── dto
│   │   │   │   ├── CustomerRequest/Response, VehicleRequest/Response, ContractRequest/Response
│   │   │   │   └── ContractStateRequest, VehicleStateRequest
│   │   │   └── mapper
│   │   │       └── CustomerRestMapper, VehicleRestMapper, ContractRestMapper,
│   │   │           RegistrationNumberFormat
│   │   └── scheduler
│   │       └── ContractScheduler, SchedulingConfiguration
│   └── out
│       ├── event
│       │   └── SpringContractEventPublisher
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
| `domain.event` | Les événements du métier : `ContractConfirmedEvent`, `ContractLateEvent` et `ContractCancelledEvent`, publiés à chaque réservation, retard et annulation (section 12). | `domain` et Java standard uniquement |
| `domain.exception` | Les exceptions métier, levées quand une règle est violée. `DomainException` est leur parent commun. Ce sont des exceptions Java pures : c'est l'Adapter IN qui les traduit en codes HTTP (409, 404…), le domaine ne connaît pas HTTP. | `domain` et Java standard uniquement |
| `domain.port.in` | Les **Ports IN** : une interface par cas d'utilisation (ex. `CreateContractUseCase` pour louer un véhicule, `DeclareVehicleBrokenDownUseCase` pour déclarer une panne). | `domain` et Java standard uniquement |
| `domain.port.out` | Les **Ports OUT** : les interfaces des besoins du domaine (ex. `VehicleRepository`), écrites avec ses propres objets. | `domain` et Java standard uniquement |
| `domain.service` | Les implémentations des Ports IN, une par notion (`CustomerService`, `VehicleService`, `ContractService`). Elles orchestrent un cas d'utilisation : charger via les Ports OUT, appliquer les règles du modèle, sauvegarder. **Pas de `@Service`** : elles reçoivent leurs Ports OUT par le constructeur. | `domain` et Java standard uniquement |
| `adapter.in.event` | Le lecteur d'événements : `CustomerNotificationListener` prévient le client, de façon asynchrone. | `domain.event`, Spring |
| `adapter.in.rest` | L'API HTTP/JSON : les contrôleurs (`@RestController`), `RestExceptionHandler`, qui traduit les exceptions métier en codes HTTP, et les filtres (`RequestLoggingFilter`, `ApiTokenFilter`). | `domain.port.in`, `domain.model`, `domain.exception`, Spring Web |
| `adapter.in.rest.dto` | Les objets JSON échangés avec les clients de l'API : `XxxRequest` (ce qu'on reçoit, validé avec Bean Validation) et `XxxResponse` (ce qu'on renvoie). Ils permettent de faire évoluer l'API sans toucher au domaine, et inversement. | Bean Validation |
| `adapter.in.rest.mapper` | Les conversions DTO ↔ objets du domaine. | `adapter.in.rest.dto`, `domain.model` |
| `adapter.in.scheduler` | `ContractScheduler` : des traitements déclenchés automatiquement chaque nuit (« le temps qui passe »). Il détecte les contrats en retard (`CheckLateContractsUseCase`), puis démarre ceux dont la date de début est arrivée (`StartDueContractsUseCase`). C'est un deuxième Adapter IN : il appelle des Ports IN, exactement comme un contrôleur. | `domain.port.in`, `domain.model`, Spring (planification) |
| `adapter.out.event` | L'écrivain d'événements : `SpringContractEventPublisher` implémente le Port OUT `ContractEventPublisher`. | `domain.port.out`, `domain.event`, Spring |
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
1. **Nos choix** : la présentation, en quatre parties de trois écrans, pour dix minutes : le besoin et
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

### 9.1 Ce qu'est un design pattern, et notre démarche

Le cours (slides 49 à 68) définit un design pattern comme une façon **connue, testée et approuvée** de
résoudre un problème qui revient souvent. Le livre du « Gang of Four » (1994 ; le cours indique 1999) les
range en trois familles :

| Famille | Ce qu'elle règle | Exemples du cours |
|---|---|---|
| **Création** | Comment fabriquer les objets | Singleton, Builder, Factory, Abstract Factory, Prototype |
| **Structure** | Comment assembler les classes | Adapter, Decorator, Composite, Facade, Proxy |
| **Comportement** | Comment les objets communiquent | Chain of Responsibility, Memento, Strategy, Template Method, State, Observer |

**Notre démarche** : partir d'un problème réel du projet, puis chercher le pattern qui le résout. Jamais
l'inverse : un pattern placé sans problème ajoute des classes pour rien, et le jury le voit tout de suite.

Chaque pattern ci-dessous est présenté de la même façon :

1. **Le problème** : ce qui nous gênait, dans notre projet ;
2. **Le pattern** : ce que dit le cours ;
3. **Comment, dans notre code** : le vrai code, et le fichier où le trouver ;
4. **Ce que ça apporte**, et ce qui se passerait sans lui.

### 9.2 La cohérence : chaque pattern a sa place dans l'hexagone

Nos patterns ne sont pas une collection. Ils ont tous **le même but que l'architecture** : garder le
métier au centre, indépendant de la technique, et rendre chaque morceau technique **remplaçable**. Chacun
se trouve à un endroit précis de l'hexagone :

```mermaid
flowchart LR
    subgraph IN["Entrée (Adapter IN)"]
        F["Filtres HTTP<br/>Template Method<br/>Chain of Responsibility"]
        C["Contrôleurs<br/>Proxy (@Transactional)"]
    end
    subgraph D["Domaine"]
        S["ContractService<br/>Strategy (Clock)"]
    end
    subgraph OUT["Sortie (Adapter OUT)"]
        A["ContractPersistenceAdapter<br/>Adapter"]
    end
    subgraph APP["Application"]
        CF["DomainConfiguration<br/>Factory, Singleton"]
    end
    O["Événements<br/>Observer"]
    F --> C --> S --> A
    CF -. fabrique et branche .-> S
    S -. publie .-> O
```

| Où | Pattern | Le fil conducteur |
|---|---|---|
| Frontière de sortie | **Adapter** | La base est branchée sur **notre** interface, et non l'inverse |
| Frontière d'entrée | **Template Method**, **Chain of Responsibility** | La technique HTTP (logs, jeton) se règle **avant** le métier, sans toucher aux contrôleurs |
| Autour des contrôleurs | **Proxy** | La transaction est ajoutée **autour** du code, sans l'écrire dedans |
| Dans le domaine | **Strategy** | Le métier utilise une horloge sans savoir laquelle |
| Au démarrage | **Factory**, **Singleton** | Un seul endroit choisit et crée les objets, puis les branche |
| Entre le domaine et ses lecteurs | **Observer** | Le métier annonce un fait sans savoir qui l'écoute |

**Le point commun** : tous reposent sur une **interface** ou une **classe abstraite** (`ContractRepository`,
`Clock`, `OncePerRequestFilter`, `ContractEventPublisher`). C'est le même outil que l'hexagone : dépendre d'une abstraction, pas d'une
implémentation. Les patterns appliquent, à l'échelle d'une classe, ce que l'architecture applique à
l'échelle de l'application (slide 74 : la conception se pense « à tous les niveaux »).

### 9.3 Adapter (structure) : brancher la base sur notre interface

**Le problème.** Le métier a besoin d'enregistrer des contrats. Il a écrit ce dont il a besoin dans une
interface, `ContractRepository` (le Port OUT). Spring Data, de son côté, nous fournit
`ContractJpaRepository`, qui sait parler à la base. Mais les deux ne se comprennent pas :

| | `ContractRepository` (notre port) | `ContractJpaRepository` (Spring Data) |
|---|---|---|
| Qui l'écrit | Le métier | La bibliothèque |
| Ce qu'il manipule | `Contract`, l'objet métier | `ContractEntity`, la ligne de la table |
| Ce qu'il connaît | Rien de technique | JPA, SQL |

**Le pattern.** Le cours (slide 60) : « rendre compatible un objet avec une interface qu'il n'implémente pas
lui-même ». Une classe implémente l'interface attendue et **délègue** à l'objet incompatible, en traduisant.

**Comment, dans notre code.** `adapter/out/persistence/ContractPersistenceAdapter.java` :

```java
@Component
public class ContractPersistenceAdapter implements ContractRepository {

    private final ContractJpaRepository contractJpaRepository;
    private final ContractPersistenceMapper mapper;

    @Override
    public Contract save(Contract contract) {
        Contract saved = mapper.toDomain(contractJpaRepository.save(mapper.toEntity(contract)));
        LOGGER.info("Enregistrement en base : contrat n°{} ({})", saved.getId(), saved.getState());
        return saved;
    }
}
```

Ligne par ligne : `implements ContractRepository` dit « je parle la langue du métier » ;
`mapper.toEntity(contract)` traduit l'objet métier en ligne de table ; `contractJpaRepository.save(...)`
délègue l'écriture à Spring Data ; `mapper.toDomain(...)` retraduit le résultat pour le métier.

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

**Ce que ça apporte.** Le métier ne voit jamais JPA. Changer de base (PostgreSQL, MongoDB, un fichier)
revient à écrire un autre adapter, sans toucher à une ligne de `ContractService`. Et dans les tests, on
branche un faux, `InMemoryContractRepository`, à la place.

**Sans lui**, `ContractService` appellerait directement `ContractJpaRepository` : le métier dépendrait de la
base, exactement ce que l'architecture en couches nous imposait et que nous voulions éviter. Ce n'est pas un
hasard si l'on parle d'« Adapter OUT » : l'hexagone applique ce pattern à toutes ses frontières.

### 9.4 Strategy (comportement) et Factory (création) : l'horloge

**Le problème.** Trois règles du métier dépendent de la date du jour : pas de location qui commence dans
le passé, le démarrage des contrats du jour, le passage en retard. Si le service appelait
`LocalDate.now()`, la date serait celle de l'ordinateur, impossible à changer. Or il nous en faut trois :

| Contexte | Ce qu'on veut | L'horloge |
|---|---|---|
| Production | L'heure réelle | `Clock.systemDefaultZone()` |
| Démonstration | Avancer d'un jour devant le jury | `DemoClock`, écrite par nous |
| Tests | Une date figée, pour des tests qui donnent toujours le même résultat | `Clock.fixed(...)` |

#### Strategy : le service utilise une horloge sans savoir laquelle

**Le pattern.** Le cours (slide 67) : des comportements **interchangeables**, derrière une même signature ;
l'objet qui les utilise ne sait pas lequel il a reçu.

**Comment, dans notre code.** `domain/service/ContractService.java` reçoit une `Clock` dans son
constructeur, et ne l'utilise que par sa signature commune :

```java
public ContractService(ContractRepository contractRepository, CustomerRepository customerRepository,
                       VehicleRepository vehicleRepository, Clock clock) {
    this.clock = clock;
}

public Contract create(Long customerId, String registrationNumber, Period period) {
    LocalDate today = LocalDate.now(clock);
}
```

`Clock` est une classe abstraite de Java. `LocalDate.now(clock)` demande la date **à l'horloge reçue**.
Notre stratégie à nous, `demo/DemoClock.java`, hérite de `Clock` et ajoute un décalage :

```java
@Component
@Profile("demo")
public class DemoClock extends Clock {

    private final AtomicInteger daysAhead = new AtomicInteger();

    public void advance(int days) {
        daysAhead.addAndGet(days);
    }

    @Override
    public Instant instant() {
        return Instant.now().atZone(getZone()).plus(daysAhead.get(), ChronoUnit.DAYS).toInstant();
    }
}
```

#### Factory : un seul endroit choisit et crée la bonne horloge

**Le pattern.** Le cours (slide 55) : « produire un objet dépendant du contexte d'exécution », derrière une
signature commune. Celui qui demande l'objet ne choisit pas sa classe.

**Comment, dans notre code.** Le contexte, c'est le **profil** Spring. `application/DomainConfiguration.java`
fabrique l'horloge système quand on n'est pas en démonstration ; en démonstration, c'est `DemoClock`
(annotée `@Profile("demo")`) qui est créée. Les tests, eux, fabriquent leur `Clock.fixed` :

```java
@Bean
@Profile("!demo")
Clock systemClock() {
    return Clock.systemDefaultZone();
}

@Bean
ContractService contractService(ContractRepository contractRepository, CustomerRepository customerRepository,
                                VehicleRepository vehicleRepository, Clock clock) {
    return new ContractService(contractRepository, customerRepository, vehicleRepository, clock);
}
```

```mermaid
classDiagram
    direction LR
    class Clock {
        <<abstract>>
        instant()
    }
    ContractService --> Clock : utilise (Strategy)
    Clock <|-- SystemClock : production
    Clock <|-- DemoClock : démonstration
    Clock <|-- FixedClock : tests
    DomainConfiguration ..> Clock : choisit et crée (Factory)
```

`SystemClock` et `FixedClock` sont les classes cachées derrière `Clock.systemDefaultZone()` et
`Clock.fixed(...)`. Seule `DemoClock` est écrite par nous.

**Retenir la différence.** Factory **choisit et crée** l'horloge, une fois, au démarrage. Strategy, c'est le
service qui **utilise** l'horloge reçue sans connaître sa classe. Les deux vont ensemble : Factory fournit
la stratégie, Strategy l'utilise.

**Ce que ça apporte.** La démo « avancer l'horloge d'un jour » et les tests de retard
(`serviceOn(TODAY.plusDays(1))`) fonctionnent **sans changer une ligne du métier**.

**Sans eux**, il faudrait attendre le lendemain pour voir un retard, et les tests dépendraient du jour où
on les lance.

### 9.5 Template Method et Chain of Responsibility (comportement) : les filtres HTTP

**Le problème.** Deux besoins techniques concernent **toutes** les requêtes : écrire dans les logs ce qui
entre et sort, et refuser une requête sans jeton d'authentification. Les écrire dans chaque méthode des
trois contrôleurs serait répétitif, et on finirait par en oublier une.

#### Template Method : Spring fixe le déroulé, nous écrivons une étape

**Le pattern.** Le cours (slide 68) : une classe abstraite fixe le déroulé d'un algorithme ; les
sous-classes ne remplissent que certaines étapes.

**Comment, dans notre code.** Spring fournit la classe abstraite `OncePerRequestFilter`. Sa méthode
`doFilter` est le déroulé : elle garantit qu'une requête n'est filtrée qu'une fois, puis appelle **nos**
étapes, `shouldNotFilter` (faut-il filtrer ?) et `doFilterInternal` (le traitement).
`adapter/in/rest/RequestLoggingFilter.java` :

```java
@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/") || "OPTIONS".equals(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        LOGGER.atLevel(level).log("Requête reçue : {} {}", request.getMethod(), request.getRequestURI());
        try {
            chain.doFilter(request, response);
        } finally {
            LOGGER.atLevel(level).log("Réponse envoyée : {} ({} ms)", response.getStatus(), duration);
        }
    }
}
```

#### Chain of Responsibility : chaque filtre passe la main au suivant, ou arrête la requête

**Le pattern.** Le cours (slide 65) : une requête traverse une chaîne de maillons ; chacun la traite puis la
passe au suivant **sans le connaître**, ou l'arrête.

**Comment, dans notre code.** Nous avons **deux** maillons, dans l'ordre fixé par `@Order` : le filtre de
logs, puis le filtre du jeton. `adapter/in/rest/ApiTokenFilter.java` montre les deux issues possibles d'un
maillon :

```java
@Component
@Order(2)
public class ApiTokenFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && MessageDigest.isEqual(header.getBytes(StandardCharsets.UTF_8), expectedHeader)) {
            chain.doFilter(request, response);
            return;
        }
        LOGGER.info("Refus avant le domaine : jeton absent ou invalide");
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
    }
}
```

- **Le jeton est bon** : `chain.doFilter(...)` passe la requête au maillon suivant, jusqu'au contrôleur.
- **Le jeton manque** : le filtre répond 401 lui-même. La chaîne s'arrête : le contrôleur et le métier ne
  sont jamais appelés.

```mermaid
flowchart LR
    R["Requête"] --> L["RequestLoggingFilter<br/>@Order(1)"]
    L --> T["ApiTokenFilter<br/>@Order(2)"]
    T -- "jeton bon" --> D["DispatcherServlet<br/>puis le contrôleur"]
    T -- "jeton absent" --> X["401, la chaîne s'arrête"]
```

`MessageDigest.isEqual` compare les deux textes en un temps constant : un attaquant ne peut pas deviner le
jeton caractère par caractère en mesurant le temps de réponse.

**Ce que ça apporte.** Chaque besoin technique tient dans **une** classe, et les contrôleurs n'en savent
rien. Ajouter un besoin (limiter le nombre de requêtes, par exemple) revient à ajouter un maillon.

**Sans eux**, chaque méthode des contrôleurs devrait vérifier le jeton et écrire les logs elle-même.

### 9.6 Proxy (structure) : la transaction

**Le problème.** Déclarer une panne modifie un véhicule **et** annule plusieurs contrats. Si une écriture
échoue au milieu, la base serait incohérente : un véhicule en panne avec des contrats encore en attente.
Tout doit réussir ou échouer ensemble (ADR-019). Mais le domaine ne connaît pas Spring : il ne peut pas
ouvrir de transaction lui-même.

**Le pattern.** Le cours (slide 63) : un objet de même type, placé **devant** l'objet réel, qui contrôle
l'accès et ajoute un comportement avant et après.

**Comment, dans notre code.** Une seule annotation, sur les contrôleurs
(`adapter/in/rest/ContractController.java`) :

```java
@RestController
@RequestMapping(ApiPaths.CONTRACTS)
@Transactional
public class ContractController {
}
```

Au démarrage, Spring ne donne pas le vrai contrôleur au reste de l'application, mais un **proxy** fabriqué
à la volée. À chaque appel, le proxy ouvre la transaction, appelle le vrai contrôleur, puis valide, ou
annule tout si une exception est levée.

```mermaid
sequenceDiagram
    participant Sp as Spring MVC
    participant P as Proxy du contrôleur
    participant C as VehicleController
    Sp->>P: changeState("AA-111-AA")
    P->>P: ouvrir la transaction
    P->>C: changeState("AA-111-AA")
    C-->>P: véhicule en panne, contrats annulés
    P->>P: valider, ou tout annuler si exception
    P-->>Sp: réponse
```

**Ce que ça apporte.** La transaction est écrite une fois, autour du code, et le domaine reste du Java pur.

### 9.7 Singleton (création) : un seul service pour toute l'application

**Le problème.** Le contrôleur REST et le planificateur ont tous deux besoin de `ContractService`. Il ne
faut pas en créer un par utilisation : il faut le **même**, partagé.

**Le pattern.** Le cours (slide 53) : garantir qu'une classe n'a qu'une seule instance, accessible à tous.

**Comment, dans notre code.** Par défaut, Spring appelle **une seule fois** chaque méthode `@Bean` et donne
le même objet à tous ceux qui le demandent (`application/DomainConfiguration.java`, ci-dessus). Le
contrôleur et `ContractScheduler` reçoivent donc la même instance dans leur constructeur.

**La différence avec le Singleton classique** : pas de constructeur privé ni de méthode `getInstance()`.
C'est Spring qui garantit l'unicité. Avantage : dans les tests, on crée autant de services que l'on veut
avec un simple `new`, ce qu'un Singleton classique empêcherait.

### 9.8 Observer (comportement) : prévenir sans savoir qui écoute

**Le problème.** Quand une réservation est confirmée, quand un véhicule n'est pas rendu à temps, ou
quand un contrat est annulé, le client doit être prévenu. Mais le métier ne doit pas savoir **comment**
(e-mail, SMS) ni **qui** d'autre pourrait être intéressé demain.

**Le pattern.** Observer : un objet annonce un changement ; ceux qui se sont abonnés sont prévenus. Celui
qui annonce ne connaît pas ses abonnés, et on peut en ajouter sans le modifier. Le cours le cite parmi les
patterns de comportement (slide 64).

**Comment, dans notre code.** Le domaine annonce par le Port OUT `ContractEventPublisher` ; le lecteur
s'abonne par une annotation :

```java
@Async
@TransactionalEventListener
public void remindLateReturn(ContractLateEvent event) {
}
```

Spring trouve tout seul la méthode qui attend ce **type** d'événement et l'appelle : un
`ContractLateEvent` va à `remindLateReturn`, un `ContractCancelledEvent` à `notifyCancellation`. Le détail
est dans la section 12.

**Où nous ne l'utilisons pas, et pourquoi.** L'annulation des contrats lors d'une panne n'est **pas** un
Observer : elle se fait tout de suite, dans la même transaction (ADR-019). Observer sert à **prévenir**,
pas à **décider**.

### 9.9 Les patterns écartés, et pourquoi

Écarter un pattern est aussi un choix à justifier :

| Pattern | Pourquoi pas | Ce que nous faisons à la place | Quand y passer |
|---|---|---|---|
| **State** | Une classe par état : cinq classes pour cinq états aux transitions simples | Une méthode par action, qui vérifie l'état (ci-dessous) | Si chaque état avait des comportements très différents |
| **Builder** | Nos objets se construisent en une ligne | Des records et des constructeurs | Si un objet avait beaucoup de champs facultatifs |
| **Decorator** | Pas besoin d'enrichir une classe existante | | Pour ajouter un cache devant un adapter, comme dans l'exemple du cours |

Ce que nous faisons à la place de State, dans `domain/model/Contract.java` :

```java
public void cancel() {
    requireState(isPending(), "Seul un contrat en attente peut être annulé");
    state = ContractState.CANCELLED;
}

private void requireState(boolean allowed, String rule) {
    if (!allowed) {
        throw new InvalidStateTransitionException(rule + " (contrat n°" + id + " : " + state + ").");
    }
}
```

Quatre méthodes de ce type (`start`, `cancel`, `markLate`, `complete`) suffisent, et toutes les règles de
transition se lisent dans un seul fichier.

Voir DECISIONS.md, ADR-023.

---


## 10. Les tests : pourquoi et comment

### 10.1 Pourquoi

Le cours (slide 70) donne trois raisons, qui s'appliquent toutes à notre sujet :

- **la non-régression** : le métier annonce que les règles vont changer. Après chaque modification, les
  51 tests vérifient qu'aucune autre règle n'est cassée ;
- **la sérénité** : on peut restructurer le code sans crainte ;
- **les cas limites** : une location qui finit le 27 et une autre qui commence le 27, un retard constaté
  le lendemain… Difficiles à vérifier à la main, faciles à écrire en test.

### 10.2 La pyramide des tests

Beaucoup de tests rapides en bas, peu de tests lents en haut :

```mermaid
flowchart TB
    I["18 tests d'intégration<br/>Spring, H2, HTTP : quelques secondes"]
    A["3 tests d'architecture<br/>lecture des imports"]
    U["30 tests unitaires<br/>domaine seul, sans Spring : une fraction de seconde"]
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

## 11. REST et RESTful : pourquoi et comment

### 11.1 REST, une architecture différente de l'hexagone ?

Le cours range REST parmi les architectures (slides 10 à 17), comme l'hexagonale. Elles ne répondent
pourtant pas à la même question, et c'est pourquoi notre présentation ne met pas REST dans le tableau des
architectures (partie 1) mais le présente comme **la norme d'échange** de notre entrée web (partie 2) :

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

### 11.2 REST ou RESTful ?

- **REST** (*Representational State Transfer*) est le **style d'architecture**, décrit par R. Fielding en
  2000.
- **RESTful** qualifie une **API qui respecte ce style**.

Le cours emploie les deux mots pour la même chose (slide 11 : « REST […], aussi appelée RESTful ») et
résume le style en **cinq règles**. Notre API les respecte toutes les cinq : elle est **RESTful** au sens
du cours.

**Le nom dit l'idée.** *Representational State Transfer* : le client et le serveur **s'échangent des
représentations** de l'état des ressources, en JSON. Pour annuler un contrat, le client envoie la
représentation de l'état voulu, `{"state": "CANCELLED"}` ; le serveur décide s'il l'accepte.

### 11.3 Pourquoi REST

- **Simple à intégrer** (slide 17) : il ne demande que HTTP et JSON. Le front, Postman ou une autre
  application peuvent nous appeler sans connaître Java.
- **Standard** : les verbes et les codes de réponse (201, 404, 409…) ont un sens connu de tous. Un
  développeur qui découvre l'API comprend la réponse sans lire notre code.
- **Sans état** : chaque requête contient tout ce qu'il faut, jeton compris. Le serveur ne garde rien entre
  deux appels.
- **Écarté** : un autre style d'appel, comme GraphQL ou gRPC, n'était pas demandé et aurait ajouté une
  technologie à apprendre, pour un front qui n'a besoin que de quelques adresses.

### 11.4 Comment : les cinq règles du cours, dans notre code

| Règle (slide 11) | Chez nous |
|---|---|
| 1. L'URI identifie la ressource | `/api/v1/contracts/4`, `/api/v1/customers/1/contracts` : des noms, jamais de verbes |
| 2. Le verbe HTTP identifie l'opération | `GET` lit, `POST` crée, `PATCH` change l'état |
| 3. La réponse HTTP représente la ressource | Du JSON, et un code : 200, 201, 400, 401, 404, 409 |
| 4. Les liens relient les ressources | Chaque réponse contient `links` vers les ressources liées |
| 5. Un paramètre comme jeton d'authentification | L'en-tête `Authorization: Bearer …`, vérifié par `ApiTokenFilter` |

#### Règle 1 : l'URI identifie la ressource

**Pourquoi.** Une adresse désigne **une chose**, pas une action. Le cours donne l'exemple
`/clients/225842/contrats/3` (slide 12) : une suite de ressources et d'identifiants.

**Comment.** Les adresses de base sont écrites une seule fois, dans `adapter/in/rest/ApiPaths.java`, et
réutilisées par les contrôleurs et par les liens :

```java
public final class ApiPaths {

    public static final String CONTRACTS = "/api/v1/contracts";
    public static final String CUSTOMERS = "/api/v1/customers";
    public static final String VEHICLES = "/api/v1/vehicles";
}
```

| Adresse | La ressource |
|---|---|
| `/api/v1/contracts` | La collection des contrats |
| `/api/v1/contracts/4` | Le contrat n°4 |
| `/api/v1/customers/1/contracts` | Les contrats du client n°1 |
| `/api/v1/vehicles/AA-111-AA/contracts` | Les contrats de la Clio |

Les deux dernières suivent la forme imbriquée du cours. Le `v1` permet de publier un jour une version 2
sans casser les clients existants.

#### Règle 2 : le verbe identifie l'opération

**Pourquoi.** L'adresse dit **quoi**, le verbe dit **quoi faire**. Le cours (slide 13) : `GET` récupère,
`POST` crée, `PATCH` met à jour une partie de la ressource.

| Opération | Verbe et adresse | Port IN appelé |
|---|---|---|
| Lister, lire | `GET /contracts`, `GET /contracts/4` | `FindContractUseCase` |
| Créer | `POST /contracts` | `CreateContractUseCase` |
| Annuler | `PATCH /contracts/4` avec `{"state": "CANCELLED"}` | `CancelContractUseCase` |
| Rendre le véhicule | `PATCH /contracts/4` avec `{"state": "COMPLETED"}` | `ReturnVehicleUseCase` |
| Déclarer une panne | `PATCH /vehicles/AA-111-AA` avec `{"state": "BROKEN_DOWN"}` | `DeclareVehicleBrokenDownUseCase` |

**Comment.** `adapter/in/rest/ContractController.java` :

```java
@PatchMapping("/{id}")
public ContractResponse changeState(@PathVariable Long id, @Valid @RequestBody ContractStateRequest request) {
    Contract contract = "CANCELLED".equals(request.state())
            ? cancelContractUseCase.cancel(id)
            : returnVehicleUseCase.returnVehicle(id);
    return mapper.toResponse(contract);
}
```

**« Avec PATCH, le client ne peut-il pas demander n'importe quel état ? »** Non, grâce à deux barrières,
les deux niveaux de validation de l'ADR-005 :

1. **La forme**, à l'entrée. `adapter/in/rest/dto/ContractStateRequest.java` n'accepte que deux valeurs :

   ```java
   public record ContractStateRequest(
           @NotNull @Pattern(regexp = "CANCELLED|COMPLETED", message = "accepte CANCELLED ou COMPLETED")
           String state) {
   }
   ```

   Demander `IN_PROGRESS` donne un **400** : seul le planificateur démarre un contrat.

2. **Le fond**, dans le domaine. Même avec une valeur acceptée, `Contract.cancel()` vérifie l'état actuel :
   annuler un contrat déjà terminé donne un **409** (`InvalidStateTransitionException`).

Le contrôleur ne décide donc rien : il **traduit** l'état demandé en appel au bon Port IN, et le domaine
juge.

**Pas de `PUT` ni de `DELETE`.** Le sujet ne demande ni de remplacer un client, ni de supprimer quoi que ce
soit. On n'ouvre pas une route sans besoin.

#### Règle 3 : la réponse HTTP représente la ressource

**Pourquoi.** La réponse contient la ressource en JSON, et un **code** dont le sens est standard
(slide 14) : le client sait réagir sans lire notre code.

| Code | Quand | Qui le décide |
|---|---|---|
| 200 OK | Lecture, changement d'état réussi | Spring, par défaut |
| 201 Created | Création réussie | `@ResponseStatus(HttpStatus.CREATED)` |
| 400 Bad Request | Champ manquant, date illisible, état non accepté, période incohérente | Bean Validation, ou le domaine (`InvalidPeriodException`) |
| 401 Unauthorized | Jeton absent ou faux | `ApiTokenFilter` |
| 404 Not Found | Client, véhicule ou contrat inconnu | Le domaine (`NotFoundException`) |
| 409 Conflict | Une règle métier refuse : véhicule en panne, déjà loué, transition interdite | Le domaine (`DomainException`) |

**Comment.** Les erreurs du domaine sont des exceptions Java, sans rien de HTTP. C'est
`adapter/in/rest/RestExceptionHandler.java` qui les traduit, et lui seul :

```java
@ExceptionHandler
public ProblemDetail handleNotFound(NotFoundException exception) {
    return refuse(HttpStatus.NOT_FOUND, exception);
}

@ExceptionHandler
public ProblemDetail handleRefusal(DomainException exception) {
    return refuse(HttpStatus.CONFLICT, exception);
}
```

Les erreurs suivent le format standard *Problem Details* (RFC 9457) : un client sait les lire sans
connaître notre API.

#### Règle 4 : les liens relient les ressources

**Pourquoi.** Un contrat **appartient** à un client et **porte sur** un véhicule. Plutôt que de donner
seulement des numéros, que le client devrait savoir transformer en adresses, la réponse donne **les
adresses elles-mêmes**. Le client suit les liens, comme on clique sur une page web.

**Comment.** Le mapper REST ajoute les liens à chaque réponse
(`adapter/in/rest/mapper/ContractRestMapper.java`) :

```java
private static Map<String, String> links(Contract contract) {
    Map<String, String> links = new LinkedHashMap<>();
    links.put("self", ApiPaths.CONTRACTS + "/" + contract.getId());
    links.put("customer", ApiPaths.CUSTOMERS + "/" + contract.getCustomerId());
    links.put("vehicle", ApiPaths.VEHICLES + "/" + contract.getRegistrationNumber());
    return links;
}
```

Ce que reçoit le client pour `GET /api/v1/contracts/5` :

```json
{
  "id": 5,
  "customerId": 1,
  "registrationNumber": "AA-111-AA",
  "startDate": "2026-12-18",
  "endDate": "2026-12-25",
  "state": "PENDING",
  "links": {
    "self": "/api/v1/contracts/5",
    "customer": "/api/v1/customers/1",
    "vehicle": "/api/v1/vehicles/AA-111-AA"
  }
}
```

Un client a de même `self` et `contracts`, un véhicule aussi. Les liens sont fabriqués dans l'Adapter IN :
le domaine ne connaît pas les adresses HTTP.

#### Règle 5 : un jeton d'authentification

**Pourquoi.** Sans jeton, n'importe qui sur le réseau pourrait annuler un contrat. REST étant **sans
état**, il n'y a pas de session : chaque requête prouve elle-même qu'elle a le droit d'être traitée.

**Comment.** Le client envoie l'en-tête standard `Authorization: Bearer location-auto-demo`. Le filtre
`ApiTokenFilter` le vérifie **avant** le contrôleur (voir son code en 9.5). Sans le bon jeton : **401**, et
ni le contrôleur ni le métier ne sont appelés.

La valeur du jeton vient de `application.properties` :

```properties
api.token=${API_TOKEN:location-auto-demo}
```

Elle se lit ainsi : « la variable d'environnement `API_TOKEN` si elle existe, sinon `location-auto-demo` ».
La valeur par défaut sert à la démonstration ; en production, on définirait `API_TOKEN` sur le serveur, et
le secret ne serait jamais écrit dans le code.

**La limite, assumée.** C'est **un** jeton partagé, pas des comptes utilisateurs. De vrais comptes
(Spring Security, OAuth 2, des jetons JWT) se brancheraient **au même endroit**, dans l'Adapter IN, sans
toucher au métier.

### 11.5 Le modèle de maturité de Richardson

Le cours le cite (slide 15). Il mesure à quel point une API utilise HTTP :

```mermaid
flowchart BT
    N0["Niveau 0 : HTTP comme simple tuyau<br/>une seule adresse pour tout"]
    N1["Niveau 1 : des ressources<br/>une adresse par notion"]
    N2["Niveau 2 : des verbes et des codes HTTP"]
    N3["Niveau 3 : des liens entre ressources<br/>notre niveau"]
    N0 --> N1 --> N2 --> N3
```

Nous sommes au **niveau 3** : nos réponses contiennent des liens vers les ressources liées, ce que demande
la règle 4 du cours.

**Pour aller plus loin, et rester honnête.** La version la plus stricte du niveau 3, appelée HATEOAS,
ajoute aussi des liens vers les **actions possibles** selon l'état : un lien « annuler » seulement si le
contrat est en attente. Nous ne l'avons pas fait : notre front connaît déjà les actions, et ces liens ne lui
apporteraient rien aujourd'hui. Spring HATEOAS permettrait de les ajouter dans l'Adapter IN.

### 11.6 Les routes de démonstration suivent aussi les règles

**Le problème.** La démonstration a besoin de trois **actions** : avancer l'horloge, lancer le planificateur
sans attendre minuit, remettre les données à zéro. Une action se nomme naturellement par un verbe
(`/clock/advance`, `/scheduler/run`, `/reset`), ce que la règle 1 interdit dans une adresse. Nos premières
routes de démonstration étaient écrites ainsi ; nous les avons corrigées, pour que **toute** l'API respecte
les règles, sans exception à justifier.

**Comment : transformer chaque action en ressource.** C'est la technique REST habituelle, de deux façons :

| Avant | Maintenant | L'idée |
|---|---|---|
| `POST /demo/clock/advance` `{"days": 1}` | `PATCH /demo/clock` `{"daysAhead": 1}` | L'horloge est une **ressource** : on envoie son nouvel état, comme `{"state": "CANCELLED"}` pour un contrat |
| `POST /demo/scheduler/run` | `POST /demo/scheduler-runs` → 201 | On **crée un passage** du planificateur ; la réponse est le rapport de ce passage |
| `POST /demo/reset` | `POST /demo/resets` → 204 | On **crée une remise à zéro** |

Dans `demo/DemoController.java` :

```java
@PatchMapping("/clock")
public ClockResponse changeClock(@Valid @RequestBody ClockRequest request) {
    clock.setDaysAhead(request.daysAhead());
    return currentDate();
}

public record ClockRequest(@Min(0) @Max(60) int daysAhead) {
}
```

**Un bénéfice de plus : l'idempotence.** `daysAhead` est une valeur **absolue** (« un jour d'avance »), pas
un incrément (« un jour de plus »). Envoyer deux fois `{"daysAhead": 1}` donne le même résultat ; avec
l'ancien `advance`, deux clics faisaient avancer de deux jours. C'est ce qu'on attend d'un `PATCH` qui
décrit un état. Le front lit l'avance actuelle (`GET /demo/clock`), puis envoie l'avance voulue.

**Ce qui ne change pas.** Ces routes n'existent qu'avec le profil `demo`, et un test vérifie qu'elles sont
absentes en production (`LocationAutoApiApplicationTests`). Un autre vérifie que l'horloge se règle sans
s'empiler, et refuse une avance négative (`setsTheDemoClockRatherThanPushingIt`).

### 11.7 Ce qui se passe pour un appel

```mermaid
sequenceDiagram
    participant F as Front
    participant T as ApiTokenFilter
    participant C as ContractController
    participant H as RestExceptionHandler
    F->>T: PATCH /api/v1/contracts/4 {"state": "CANCELLED"}<br/>Authorization: Bearer ...
    alt jeton absent ou faux
        T-->>F: 401 Unauthorized
    else jeton bon
        T->>C: la requête continue
        alt accepté par le domaine
            C-->>F: 200 OK + le contrat en JSON, avec ses liens
        else refusé par le domaine
            C->>H: InvalidStateTransitionException
            H-->>F: 409 Conflict + ProblemDetail (title, detail, code)
        end
    end
```

Voir DECISIONS.md, ADR-016 et ADR-025.

---

## 12. L'événementiel : pourquoi et comment

### 12.1 Ce que dit le cours

Le cours (slides 18 à 22) décrit l'architecture événementielle avec trois acteurs :

- un **écrivain** (ou producteur) détecte un événement, le représente sous forme de message et le
  **publie** dans une file. Il **ignore** qui le lira et ce qui en découlera ;
- une **file** transporte les événements ;
- un **lecteur** (ou consommateur) prend l'événement dans la file et le traite **de façon asynchrone**,
  c'est-à-dire plus tard, sans faire attendre l'écrivain.

Un événement, c'est « un changement d'état significatif » (slide 19). L'intérêt : l'écrivain et le lecteur
sont **faiblement couplés**. On peut ajouter un lecteur sans toucher à l'écrivain.

### 12.2 Pourquoi chez nous

**Le besoin.** Trois moments de la vie d'un contrat concernent le client, sans qu'il soit forcément
devant l'écran :

| Événement | Quand | Ce que le client reçoit |
|---|---|---|
| `ContractConfirmedEvent` | Une réservation est créée | « Votre réservation est confirmée », avec les dates |
| `ContractLateEvent` | La nuit, le planificateur passe un contrat en retard | « Le véhicule devait être rendu le … » |
| `ContractCancelledEvent` | Un contrat est annulé : à sa demande, panne, véhicule non rendu | « Votre contrat est annulé », avec la raison |

Les deux derniers sont les plus importants : le client n'a rien fait, c'est le système qui a changé
l'état de son contrat. Sans message, il ne le saurait pas.

**Pourquoi un événement, et pas un simple appel ?**

| Question | Un appel direct dans `ContractService` | Un événement |
|---|---|---|
| Le métier doit-il savoir **comment** on prévient ? | Oui : e-mail, SMS… dans le service | Non : il dit seulement « ce contrat est annulé », « en retard »… |
| Ajouter un autre lecteur (statistiques, SMS) ? | Modifier le service | Ajouter un lecteur, sans toucher au métier |
| Si l'envoi de l'e-mail est lent ? | La requête attend | La réponse part tout de suite, l'envoi suit |
| Si l'envoi échoue ? | L'annulation risque d'échouer avec lui | L'annulation est déjà enregistrée |

**Ce qui reste synchrone, et pourquoi.** La **réservation**, le **passage en retard** et l'**annulation**
eux-mêmes ne sont pas des événements : ce sont des décisions du métier, prises tout de suite. Par exemple,
l'annulation : elle se fait
tout de suite, dans la même transaction que la panne (ADR-019). Un véhicule en panne avec des contrats
encore en attente serait une incohérence. L'événement sert à **prévenir**, pas à **décider**.

C'est le cas que nous avions annoncé dans le choix des architectures (ADR-021) : l'événementielle **s'ajoute**
à l'hexagonale et à REST, pour une tâche précise. Les architectures se combinent.

### 12.3 Comment : l'événement traverse l'hexagone

```mermaid
flowchart LR
    subgraph D["Domaine"]
        S["ContractService<br/>VehicleService"]
        E["ContractConfirmedEvent<br/>ContractLateEvent<br/>ContractCancelledEvent"]
        P["Port OUT<br/>ContractEventPublisher"]
    end
    W["Adapter OUT, l'écrivain<br/>SpringContractEventPublisher"]
    Q["File interne<br/>de Spring"]
    L["Adapter IN, le lecteur<br/>CustomerNotificationListener"]
    S -- crée --> E
    S -- "publish(event)" --> P
    P -. implémenté par .- W
    W --> Q -- "asynchrone,<br/>après validation" --> L
```

Le schéma suit exactement l'hexagone : le domaine **déclare son besoin** dans un Port OUT ; un Adapter OUT
le réalise ; un Adapter IN reçoit l'événement.

**1. Les événements : des faits du métier.** Dans `domain/event/`. Chacun est un `record` : un fait passé
ne change plus. Ils partagent une interface, `ContractEvent`, qui dit ce que tout événement de contrat
contient :

```java
public sealed interface ContractEvent permits ContractConfirmedEvent, ContractLateEvent, ContractCancelledEvent {

    Long contractId();

    Long customerId();

    String registrationNumber();
}
```

`sealed … permits` : la liste des événements est **fermée**, le compilateur connaît les trois. Chaque
événement ajoute ce qui lui est propre :

```java
public record ContractConfirmedEvent(Long contractId, Long customerId, String registrationNumber,
                                     LocalDate startDate, LocalDate endDate) implements ContractEvent {
}

public record ContractLateEvent(Long contractId, Long customerId, String registrationNumber, LocalDate endDate)
        implements ContractEvent {
}

public record ContractCancelledEvent(Long contractId, Long customerId, String registrationNumber, Reason reason)
        implements ContractEvent {

    public enum Reason {
        CUSTOMER_REQUEST,
        VEHICLE_BROKEN_DOWN,
        VEHICLE_NOT_RETURNED
    }
}
```

**Pourquoi un type par événement, et pas un seul avec un champ « type » ?** Chaque événement porte des
données différentes (des dates pour la confirmation, une raison pour l'annulation). Avec un type par
événement, chaque lecteur reçoit exactement ce dont il a besoin, et Spring choisit le bon lecteur selon le
type.

**2. Le besoin du métier : un Port OUT.** `domain/port/out/ContractEventPublisher.java`. Le domaine dit
« je publie », sans savoir où ni comment :

```java
public interface ContractEventPublisher {

    void publish(ContractEvent event);
}
```

Un seul port pour les trois événements : le métier n'a qu'une façon de dire « il s'est passé quelque
chose ».

**3. Le métier publie juste après chaque décision.** Dans `domain/service/ContractService.java`, à la
création :

```java
Contract saved = contractRepository.save(new Contract(customerId, registrationNumber, period));
eventPublisher.publish(new ContractConfirmedEvent(saved.getId(), customerId, registrationNumber,
        period.startDate(), period.endDate()));
return saved;
```

Quand le planificateur constate un retard :

```java
contract.markLate();
Contract saved = contractRepository.save(contract);
eventPublisher.publish(new ContractLateEvent(saved.getId(), saved.getCustomerId(),
        saved.getRegistrationNumber(), saved.getPeriod().endDate()));
```

Quand le planificateur annule un contrat :

```java
if (vehicle.isBrokenDown() || vehicleNotReturned) {
    contract.cancel();
    Contract saved = contractRepository.save(contract);
    publishCancellation(saved, vehicle.isBrokenDown()
            ? ContractCancelledEvent.Reason.VEHICLE_BROKEN_DOWN
            : ContractCancelledEvent.Reason.VEHICLE_NOT_RETURNED);
    return saved;
}
```

Même chose dans `cancel` (raison `CUSTOMER_REQUEST`) et dans `VehicleService.declareBrokenDown` (raison
`VEHICLE_BROKEN_DOWN`).

**4. L'écrivain : un Adapter OUT.** `adapter/out/event/SpringContractEventPublisher.java` dépose
l'événement dans la file interne de Spring :

```java
@Component
public class SpringContractEventPublisher implements ContractEventPublisher {

    @Override
    public void publish(ContractEvent event) {
        LOGGER.info("Événement publié : {} pour le contrat n°{}", event.getClass().getSimpleName(), event.contractId());
        applicationEventPublisher.publishEvent(event);
    }
}
```

**5. Le lecteur : un Adapter IN.** `adapter/in/event/CustomerNotificationListener.java`, une méthode par
événement :

```java
@Async
@TransactionalEventListener
public void confirmReservation(ContractConfirmedEvent event) {
    LOGGER.info("Notification au client n°{} : votre réservation n°{} sur {} du {} au {} est confirmée.", ...);
}

@Async
@TransactionalEventListener
public void remindLateReturn(ContractLateEvent event) {
    LOGGER.info("Notification au client n°{} : le véhicule {} du contrat n°{} devait être rendu le {}.", ...);
}

@Async
@TransactionalEventListener
public void notifyCancellation(ContractCancelledEvent event) {
    LOGGER.info("Notification au client n°{} : votre contrat n°{} sur {} est annulé, {}.", ...);
}
```

**Comment Spring sait quelle méthode appeler ?** Par le **type du paramètre** : un `ContractLateEvent`
publié n'appelle que `remindLateReturn`. C'est l'équivalent, dans le cours, d'une file par type
d'événement (slide 21).

Les deux annotations font tout le travail :

| Annotation | Ce qu'elle fait | Pourquoi |
|---|---|---|
| `@TransactionalEventListener` | Le lecteur n'est appelé **qu'après la validation** de la transaction | Si l'annulation échoue et que tout est annulé, on ne prévient pas le client d'une annulation qui n'a pas eu lieu |
| `@Async` | Le lecteur tourne dans un **autre fil d'exécution** | La réponse HTTP part sans attendre la notification : c'est l'asynchrone du cours |

`@Async` ne fonctionne qu'une fois activé, par `@EnableAsync` dans `adapter/in/event/AsyncConfiguration.java`.

### 12.4 Ce que l'on voit

Réserver, déclarer la Clio en panne, puis régler l'horloge six jours plus tard et lancer le planificateur.
Voici la console (extrait réel, port 8099). Entre crochets, le nom du **fil d'exécution** qui écrit la ligne :

```
[nio-8099-exec-5] Requête reçue : POST /api/v1/contracts
[nio-8099-exec-5] Enregistrement en base : contrat n°8 (PENDING)
[nio-8099-exec-5] Événement publié : ContractConfirmedEvent pour le contrat n°8
[nio-8099-exec-5] Réponse envoyée : 201 (7 ms)
[task-7] Notification au client n°2 : votre réservation n°8 sur EE-555-EE du 2027-01-05 au 2027-01-10 est confirmée.

[nio-8099-exec-3] Requête reçue : PATCH /api/v1/vehicles/AA-111-AA
[nio-8099-exec-3] Enregistrement en base : contrat n°5 (CANCELLED)
[nio-8099-exec-3] Événement publié : ContractCancelledEvent pour le contrat n°5
[nio-8099-exec-3] Enregistrement en base : véhicule AA-111-AA (BROKEN_DOWN)
[task-8] Notification au client n°1 : votre contrat n°5 sur AA-111-AA est annulé, le véhicule est en panne.
[nio-8099-exec-3] Réponse envoyée : 200 (10 ms)

[nio-8099-exec-2] Requête reçue : PATCH /api/v1/demo/clock
[nio-8099-exec-2] Réponse envoyée : 200 (1 ms)
[nio-8099-exec-4] Requête reçue : POST /api/v1/demo/scheduler-runs
[nio-8099-exec-4] Enregistrement en base : contrat n°2 (LATE)
[nio-8099-exec-4] Événement publié : ContractLateEvent pour le contrat n°2
[nio-8099-exec-4] Enregistrement en base : véhicule DD-444-DD (RENTED)
[nio-8099-exec-4] Enregistrement en base : contrat n°7 (IN_PROGRESS)
[nio-8099-exec-4] Enregistrement en base : contrat n°4 (CANCELLED)
[nio-8099-exec-4] Événement publié : ContractCancelledEvent pour le contrat n°4
[task-1] Notification au client n°2 : le véhicule BB-222-BB du contrat n°2 devait être rendu le 2026-12-21.
[task-2] Notification au client n°4 : votre contrat n°4 sur CC-333-CC est annulé, le véhicule n'a pas été rendu à temps.
[nio-8099-exec-4] Réponse envoyée : 201 (10 ms)
```

**La preuve de l'asynchrone, c'est le nom du fil**, pas l'ordre des lignes : la requête est traitée par
`nio-8099-exec-…`, un fil de Tomcat ; la notification par `task-…`, un fil réservé aux tâches `@Async`.
Les deux avancent en parallèle : selon la charge, la notification s'écrit avant ou après la réponse.

On voit aussi que **la notification attend la fin de la transaction** : pour la panne, le véhicule est
enregistré *après* la publication, mais la notification n'arrive qu'une fois tout validé
(`@TransactionalEventListener`).

### 12.5 Simple, et ce qu'il faudrait pour aller plus loin

Nous avons gardé la version la plus simple qui respecte le cours :

| Ce que nous avons | Ce qu'un vrai système aurait | Ce qui changerait chez nous |
|---|---|---|
| Une **file interne** à l'application (Spring) | Une file **externe** (RabbitMQ, Kafka), lue par d'autres applications (slide 20) | Seulement l'Adapter OUT |
| Une notification **écrite dans les logs** | Un vrai e-mail (`JavaMailSender`) | Seulement l'Adapter IN |
| Trois types d'événement, triés par Spring selon leur type | Une file par type d'événement (slide 21) | Seulement l'Adapter OUT |
| Pas de file de rejet : un échec est perdu | Une file de rejet, pour rejouer les événements en erreur (slide 22) | Une configuration de la file externe |

Dans tous les cas, **le domaine ne change pas** : c'est l'intérêt d'avoir mis la publication derrière un
Port OUT.

### 12.6 Le pattern derrière : Observer

L'écrivain ne connaît pas ses lecteurs, et on peut en ajouter sans le modifier : c'est le pattern
**Observer** (voir 9.8). L'architecture événementielle est l'Observer appliqué entre des applications ;
chez nous, il est appliqué à l'intérieur d'une seule.

### 12.7 Comment le tester

- **Test unitaire**, sans Spring : un faux écrivain, `RecordingEventPublisher`, garde les événements dans
  une liste. Les tests vérifient que chaque décision publie le bon événement, avec les bonnes données :
  `confirmsEachNewReservation`, `remindsTheCustomerOnlyOnceTheContractIsLate` (pas de rappel le dernier
  jour, un rappel le lendemain) et `announcesEachCancellationWithItsReason`.
- **Tests d'intégration** : le test attend que la notification apparaisse dans la console, après une
  réservation (`confirmsANewReservationToTheCustomer`), un retard (`remindsTheCustomerWhoseVehicleIsLate`)
  et une panne (`notifiesTheCustomerAfterABreakdownCancelledTheirContract`). Il attend, car le lecteur est
  asynchrone.

Voir DECISIONS.md, ADR-026 et ADR-027.

---

## 13. Tous nos choix, en un coup d'œil : pourquoi et comment

Chaque ligne renvoie à la section qui l'explique en détail, et à la décision (ADR) dans DECISIONS.md.

| Choix | Pourquoi | Comment, dans le code | Pour en savoir plus |
|---|---|---|---|
| **Architecture hexagonale** | Les règles vont changer : on les met au centre, indépendantes de la base et du web | `domain` ne dépend de rien ; `adapter` dépend de `domain` | Sections 1 à 5, ADR-001 |
| **Un domaine sans Spring, vérifié** | Une règle d'architecture qui n'est pas vérifiée finit par être oubliée | `ArchitectureTest` lit les imports et échoue si le domaine importe Spring | Section 4, ADR-002, ADR-008 |
| **Un Port IN par cas d'utilisation** | Chaque entrée ne voit que ce dont elle a besoin | `CreateContractUseCase`, `CancelContractUseCase`… implémentés par `ContractService` | Section 5, ADR-012 |
| **Ports OUT écrits par le métier** | Le métier dit ce dont il a besoin, la technique s'adapte | `ContractRepository` (domaine), implémenté par `ContractPersistenceAdapter` | Section 9.3, ADR-001 |
| **Un assembleur unique** | Un seul endroit crée et branche les objets | `DomainConfiguration`, avec des méthodes `@Bean` | Section 9.4, ADR-009 |
| **API RESTful** | Simple à appeler, standard, et annoncée par le groupe | Les cinq règles du cours : noms dans les adresses, verbes, codes, liens, jeton | Section 11, ADR-016, ADR-025 |
| **`PATCH` pour changer un état** | Règle 2 du cours : le verbe dit l'opération | `PATCH /contracts/4` avec `{"state": "CANCELLED"}`, limité par `ContractStateRequest` | Section 11.4 |
| **Des liens dans chaque réponse** | Règle 4 : le client suit les liens au lieu de fabriquer les adresses | Les mappers REST ajoutent `links`, construits avec `ApiPaths` | Section 11.4 |
| **Un jeton d'authentification** | Règle 5 : sans lui, n'importe qui pourrait annuler un contrat | `ApiTokenFilter` vérifie `Authorization: Bearer …`, sinon 401 | Sections 9.5 et 11.4 |
| **L'événementiel pour prévenir** | Prévenir le client (réservation, retard, annulation) sans mêler l'envoi au métier ni faire attendre la réponse | Trois records `ContractEvent`, Port OUT `ContractEventPublisher`, lecteur `@Async @TransactionalEventListener` | Section 12, ADR-026 |
| **Validation à deux niveaux** | La forme se vérifie à l'entrée, le fond dans le métier | `@Valid` et `@NotBlank` sur les DTO (400) ; exceptions du domaine (409) | Section 5, ADR-005 |
| **Les erreurs traduites en un seul endroit** | Le domaine ne connaît pas HTTP | `RestExceptionHandler` transforme chaque exception en code HTTP | Section 11.4, ADR-016 |
| **La transaction dans l'Adapter IN** | Une panne modifie plusieurs objets : tout ou rien | `@Transactional` sur les contrôleurs et le planificateur (Proxy) | Section 9.6, ADR-019 |
| **Une horloge injectée** | Tester et montrer le temps qui passe sans attendre | `Clock` dans `ContractService` (Strategy), choisie par profil (Factory) | Section 9.4, ADR-018 |
| **Un planificateur** | Les retards et les démarrages arrivent sans que personne n'agisse | `ContractScheduler`, `@Scheduled` chaque nuit à 0 h 05 | Section 5, ADR-013 |
| **Des filtres pour les logs et le jeton** | Un besoin commun à toutes les requêtes s'écrit une fois | `RequestLoggingFilter`, `ApiTokenFilter` (Template Method, Chain of Responsibility) | Section 9.5, ADR-022 |
| **Des records pour les DTO et les valeurs** | Des données qui ne changent pas | `ContractRequest`, `Period`, les trois événements | Section 5 |
| **Des classes pour `Contract` et `Vehicle`** | Leur état change, mais seulement par des transitions contrôlées | Un seul champ modifiable, aucun setter, des méthodes `cancel`, `start`… | Section 9.9, ADR-023 |
| **Une base H2 en mémoire** | Rien à installer, données identiques à chaque démarrage | H2 et `data.sql` ; le métier l'ignore grâce au Port OUT | ADR-014 |
| **Un profil de démonstration** | Montrer les règles au jury sans polluer la production | `@Profile("demo")` : `DemoClock`, `DemoController`, absents en production | ADR-018 |
| **Des tests avec des faux écrits à la main** | Tester le métier seul, vite, sur n'importe quelle date | `InMemoryContractRepository`, `RecordingEventPublisher`, `Clock.fixed` | Section 10, ADR-024 |
| **Un front séparé, sans framework** | Un support de soutenance, pas le livrable | HTML, CSS et JavaScript, qui appellent l'API | ADR-015, ADR-017 |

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
