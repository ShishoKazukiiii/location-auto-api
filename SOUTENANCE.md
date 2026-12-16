# Soutenance — le script

**10 minutes de présentation, puis 5 minutes de questions.** Quatre personnes : **2 min 30 chacune**. Ce
document est pour le groupe : il n'est pas montré.

## Les consignes

Le sujet demande de « présenter et justifier vos choix ». Les consignes précisent trois thèmes, à expliquer
chaque fois avec **le pourquoi et le comment** :

1. l'architecture ;
2. les design patterns ;
3. les tests unitaires.

C'est l'ordre du cours : l'architecture (slides 4 à 48), les design patterns (49 à 68), puis les tests
(69 à 74). La soutenance suit ce plan, et **chaque partie montre du code**.

```mermaid
flowchart LR
    P1["1. Le besoin<br/>et l'architecture"] --> P2["2. Le trajet<br/>d'une requête"]
    P2 --> P3["3. Les design<br/>patterns"]
    P3 --> P4["4. Les tests<br/>et le bilan"]
    P4 --> Q["5 min de<br/>questions"]
```

| Partie | Écran 1 | Écran 2 | Écran 3 |
|---|---|---|---|
| 1. Le besoin et l'architecture | Le besoin | Les architectures du cours | L'hexagone dans notre code, et le test d'architecture |
| 2. Le trajet d'une requête | REST | Le contrôleur, en code | **Démo** : la console |
| 3. Les design patterns | Un pattern par problème | Factory et Strategy, **démo** de l'horloge | Les patterns de Spring ; les écartés |
| 4. Les tests et le bilan | Un test unitaire | Le faux repository | La pyramide des tests, et le bilan |

| Partie | Profil | Difficulté |
|---|---|---|
| 1 | À l'aise à l'oral, et avec un peu de code ; ouvre la soutenance | Moyenne |
| 2 | À l'aise avec IntelliJ et la console : deux démos | Élevée |
| 3 | Celui qui connaît le mieux le code | **La plus élevée** |
| 4 | Posé, rigoureux ; conclut la soutenance | Moyenne |

## Comment lire ce script

- Le texte en citation est **à dire**. Les écrans n'affichent que des mots-clés : c'est vous qui
  expliquez. Gardez les idées et leur ordre, avec vos propres mots.
- **[Écran]**, **[Clic]** et **[Pause]** sont des gestes, à ne pas lire.
- Les schémas et les encadrés « Pour comprendre » sont **pour vous**, pas pour le jury.
- Avant chaque lancement, annoncez ce qui va se passer. Un clic sur **« Nos choix »** ramène à l'écran où
  l'on était.
- **Chronométrez-vous.** 2 min 30, c'est environ 300 mots dits calmement, moins le temps des démos.
- **Les questions comptent pour un tiers du temps.** Chacun doit connaître les « Questions probables » de
  sa partie, et celles de la partie 1.

**Qui est qui à l'écran.** Les résultats affichent des numéros et des immatriculations, pas des prénoms :
le contrat de David est le n°4, sur la Citroën C3 (CC-333-CC) ; celui d'Alice, le n°5, sur la Renault Clio
(AA-111-AA).

---

## Partie 1 — Le besoin et l'architecture

**L'idée à faire passer :** les règles vont bouger, donc on les met au centre, et un test garantit que
rien ne les fait dépendre de la technique.

### 0:00 — Le besoin

**[Écran 1]** « Trois notions, et des règles qui les croisent »

> Bonjour à tous. Nous allons vous présenter notre solution pour la gestion des locations automobiles :
> l'architecture, les design patterns, puis les tests.
>
> Le métier nous a donné trois notions : des clients, des véhicules, et des contrats qui les relient. Trois
> points nous ont guidés : il manque des règles, donc elles vont bouger ; un retard arrive sans que
> personne n'agisse ; et une panne touche plusieurs contrats. Notre priorité : changer une règle sans
> toucher au reste.

### 0:35 — Les architectures du cours

**[Clic]** flèche droite. **[Écran 2]** « Les architectures du cours, et notre choix »

> Pour ranger l'intérieur, le cours présente deux architectures : en couches, le métier dépend de la
> base ; nous voulions l'inverse, d'où l'hexagonale. L'événementielle traite des messages plus tard : pas
> pour réserver, qui attend une réponse, mais nous l'utilisons pour prévenir le client : réservation
> confirmée, retard, annulation. MCP ouvrirait l'application aux agents IA : ce n'était pas demandé. Ces choix se
> combinent.

### 1:25 — L'hexagone dans notre code

**[Clic]** flèche droite. **[Écran 3]** « L'hexagone dans notre code, vérifié par un test »

> Au centre, le domaine : nos règles, en Java pur. Autour, les ports, des interfaces. Dehors, les adapters :
> le contrôleur à gauche, la base à droite. Dans le code, l'interface ContractRepository est écrite par le
> métier, sans JPA ni SQL, et la classe qui parle à la base l'implémente : c'est la base qui dépend du
> métier. Et un test d'architecture lit les imports : si quelqu'un importe Spring dans le domaine, il
> échoue, comme ici.

### 2:20 — Transition

> Suivons maintenant une requête, de l'entrée à la base.

### Pour comprendre

Le sens des dépendances. Une flèche se lit « dépend de » :

```mermaid
flowchart LR
    subgraph couches["En couches"]
        direction TB
        C1["Présentation"] --> C2["Métier"] --> C3["Accès aux données"]
    end
    subgraph hexa["Hexagonale"]
        direction LR
        H1["Entrées<br/>REST, planificateur"] --> H2["Métier"]
        H3["Sorties<br/>base de données"] --> H2
    end
```

| Zone | Nos classes |
|---|---|
| Domaine | `Contract`, `Period`, `ContractService` |
| Ports IN | `CreateContractUseCase`, `CancelContractUseCase`… |
| Ports OUT | `ContractRepository`, `CustomerRepository`, `VehicleRepository`, `ContractEventPublisher` |
| Adapters IN | `ContractController`, `ContractScheduler`, `CustomerNotificationListener` |
| Adapters OUT | `ContractPersistenceAdapter`, `SpringContractEventPublisher` |
| Application | `DomainConfiguration`, qui assemble au démarrage |

**À maîtriser :** slides 4 à 48, dont 18 à 22 pour l'événementiel ; ADR-001, 002, 008, 009, 026 ;
`ArchitectureTest`, section 12 d'EXPLICATION.md.

### Questions probables

- **N'est-ce pas trop pour trois notions ?** Pour de la simple saisie, si. Ici, les règles se croisent,
  dépendent du temps et vont évoluer.
- **Quel est le prix de ce choix ?** Un contrat existe sous trois formes : le JSON (`ContractRequest`),
  l'objet métier (`Contract`), la ligne en base (`ContractEntity`). Deux mappers traduisent entre elles :
  une notion, cinq classes. En échange, renommer un champ du JSON ne touche ni les règles ni les tables.
- **Quelle différence entre un port et un adapter ?** Le port est une interface : il dit ce qu'il faut
  faire. L'adapter est une classe : il dit comment, avec une technologie précise.
- **Comment combinez-vous l'hexagonale et l'événementielle ?** À chaque réservation, retard ou annulation,
  le domaine publie un événement (`ContractConfirmedEvent`, `ContractLateEvent`, `ContractCancelledEvent`)
  par un Port OUT. L'écrivain est un Adapter OUT, le lecteur, qui prévient le
  client, un Adapter IN. Le lecteur est asynchrone (`@Async`) et n'est appelé qu'après la validation de la
  transaction (`@TransactionalEventListener`).
- **Quels événements, et pourquoi ceux-là ?** Les trois moments qui concernent le client. Le retard et
  l'annulation sont décidés par le système, sans que le client agisse : sans message, il ne le saurait
  pas. Spring appelle la méthode du lecteur qui attend ce type d'événement.
- **Pourquoi l'annulation elle-même n'est-elle pas un événement ?** Elle doit se faire dans la même
  transaction que la panne : sinon, un véhicule en panne garderait un moment des contrats en attente.
  L'événement sert à prévenir, pas à décider.
- **Votre file d'événements, c'est Kafka ?** Non : la file interne de Spring, la plus simple. Passer à
  RabbitMQ ou Kafka ne changerait que l'Adapter OUT. Il n'y a pas de file de rejet (slide 22) : c'est la
  limite de cette version simple.
- **Le cours présente REST comme une architecture : pourquoi n'est-il pas dans votre tableau ?** Pour nous,
  REST est une norme d'échange : il dit comment on appelle l'application par HTTP, pas comment son code
  est organisé. Chez nous, c'est la forme de l'Adapter IN, présentée en partie 2 avec ses cinq règles.
- **Et MCP, concrètement ?** Un serveur MCP exposerait des *tools*, comme « créer un contrat ». Il
  appellerait le même `CreateContractUseCase` que le contrôleur, avec les mêmes règles.
- **Et les microservices ?** Ils ne sont pas dans le cours. Trois notions très liées, une seule équipe :
  une panne modifie le véhicule et annule ses contrats dans une seule transaction.
- **Comment Spring relie-t-il tout cela ?** `DomainConfiguration` crée les services du domaine et leur
  donne les adapters. Elle assemble, elle ne contient aucune règle.

---

## Partie 2 — Le trajet d'une requête

**L'idée à faire passer :** l'entrée traduit, elle ne décide pas.

### 0:00 — REST

**[Écran 1]** « Notre entrée est une API RESTful : les cinq règles du cours »

> Merci. Une requête arrive par notre API RESTful : HTTP et JSON. Elle respecte les cinq règles du cours.
> L'adresse désigne une ressource, jamais une action : le contrat numéro 4. Le verbe dit l'opération :
> GET lit, POST crée, PATCH change l'état ; pour annuler, on envoie l'état voulu, et le domaine décide. La
> réponse : du JSON et un code. Chaque contrat donne les liens vers son client et son véhicule. Et chaque
> requête porte un jeton, sinon 401. C'est le niveau 3 de Richardson.

### 0:45 — Le contrôleur, en code

**[Clic]** flèche droite. **[Écran 2]** « Dans le code, l'entrée transmet et traduit, elle ne juge pas »

> Le contrôleur vérifie la forme avec Valid : un champ manquant donne un 400. Puis il appelle une
> interface du métier, et traduit la réponse. Aucune règle ici. En bas, les refus du métier, des exceptions
> Java, deviennent un code HTTP ici, et seulement ici.

### 1:25 — La preuve, avec la console

**[Clic]** flèche droite. **[Écran 3]** « Le trajet se lit dans les logs du serveur ». Console visible.

> Vérifions côté serveur. Une date illisible :

**[Clic]** « Lancer en direct » sur « Une date illisible ». **[Montrer la console]**

> Refus avant le domaine, 400 : le métier n'a pas été appelé. Maintenant, un véhicule en panne :

**[Clic]** « Nos choix », puis « Un véhicule en panne ». **[Montrer la console]**

> Refus du domaine, 409, et aucune ligne « Enregistrement en base ».

### 2:20 — Transition

> Pour écrire ces classes, nous nous sommes appuyés sur des solutions connues : les design patterns.

### Pour comprendre

```mermaid
sequenceDiagram
    participant S as Site web
    participant C as ContractController (Adapter IN)
    participant D as ContractService (domaine)
    participant A as ContractPersistenceAdapter (Adapter OUT)
    participant B as Base H2
    S->>C: POST /contracts (JSON)
    alt format invalide
        C-->>S: 400, le domaine n'est pas appelé
    else format correct
        C->>D: create(client, immatriculation, période)
        alt une règle refuse
            D-->>C: exception du domaine
            C-->>S: 409
        else accepté
            D->>A: save(contrat)
            A->>B: INSERT INTO contracts
            C-->>S: 201
        end
    end
```

| Règle REST (slide 11) | Chez nous | Où dans le code |
|---|---|---|
| 1. L'URI identifie la ressource | `/api/v1/contracts/4`, `/api/v1/customers/1/contracts` | `ApiPaths` |
| 2. Le verbe identifie l'opération | `GET` lit, `POST` crée, `PATCH` change l'état | `ContractController.changeState` |
| 3. La réponse HTTP représente la ressource | JSON, codes 200, 201, 400, 401, 404, 409 | `RestExceptionHandler` |
| 4. Les liens relient les ressources | `links` : `self`, `customer`, `vehicle` | `ContractRestMapper.links` |
| 5. Un jeton d'authentification | `Authorization: Bearer location-auto-demo` | `ApiTokenFilter` |

**Console attendue pour le véhicule en panne** (la ligne `demo/resets` vient du rechargement des données ; le
jeton est vérifié sans rien écrire quand il est bon) :

```
Requête reçue : POST /api/v1/demo/resets
Réponse envoyée : 204
Requête reçue : POST /api/v1/contracts
Refus du domaine : VehicleUnavailableException traduite en 409
Réponse envoyée : 409
```

**À maîtriser :** slides 10 à 17 du cours ; ADR-005, 016, 019, 022, 025 ; `ContractController`,
`RestExceptionHandler`.

### Questions probables

- **Qui reçoit vraiment la requête ?** Tomcat, intégré à Spring Boot, puis `DispatcherServlet`, l'unique
  servlet de Spring, qui choisit la méthode du contrôleur d'après l'adresse et le verbe.
- **REST ou RESTful ?** REST est le style, RESTful une API qui le respecte. Le cours emploie les deux mots
  pour la même chose, et nous respectons ses cinq règles.
- **Avec `PATCH`, le client peut-il demander n'importe quel état ?** Non. `ContractStateRequest` n'accepte
  que `CANCELLED` et `COMPLETED` (400 sinon), et le domaine refuse une transition interdite, comme annuler
  un contrat terminé (409). Le client exprime un souhait, le domaine décide.
- **Votre jeton, c'est de la vraie sécurité ?** C'est un jeton unique, partagé, lu dans la variable
  d'environnement `API_TOKEN`. De vrais comptes (Spring Security, OAuth 2) se brancheraient au même
  endroit, dans l'Adapter IN, sans toucher au métier.
- **Et les routes de démonstration ?** Elles suivent aussi les règles : chaque action est devenue une
  ressource. L'horloge se règle avec `PATCH /demo/clock` `{"daysAhead": 1}`, comme l'état d'un contrat ;
  lancer le planificateur, c'est créer un passage, `POST /demo/scheduler-runs`. Elles n'existent qu'avec
  le profil `demo`.
- **Pourquoi pas de `PUT` ni de `DELETE` ?** Le sujet ne demande ni de modifier ni de supprimer. Nous
  n'ouvrons pas de route sans besoin.
- **Pourquoi `/api/v1` ?** Pour publier un jour une version 2 sans casser les clients existants.
- **Pourquoi la transaction est-elle sur le contrôleur ?** Une panne modifie un véhicule et plusieurs
  contrats : tout doit réussir ou échouer ensemble. Le domaine ne connaît pas Spring.
- **Une fin avant le début donne quel code ?** 400, comme un début dans le passé : c'est le domaine qui
  refuse, mais la demande est incorrecte en elle-même. Le champ `code` de la réponse le précise.
- **Bean Validation et le domaine, quelle différence ?** Bean Validation vérifie la forme à l'entrée
  (`@NotBlank`, `@Past`) ; le domaine vérifie le fond (chevauchement, panne). Le domaine ne dépend donc
  d'aucune bibliothèque.
- **Pourquoi des records pour les DTO ?** Ils transportent des données qui ne changent pas. `Contract`
  et `Vehicle`, eux, changent d'état : ce sont des classes, avec un seul champ modifiable et aucun setter.

---

## Partie 3 — Les design patterns

**L'idée à faire passer :** nous sommes partis de nos problèmes pour choisir un pattern, pas l'inverse.

### 0:00 — Un pattern par problème

**[Écran 1]** « Un pattern pour chaque problème »

> Merci. Un design pattern, c'est une solution connue à un problème qui revient souvent, rangée dans une
> famille : création, structure ou comportement. Nous sommes partis de nos problèmes. Le premier, vous
> l'avez vu : ContractPersistenceAdapter rend Spring Data compatible avec notre interface. C'est le
> pattern Adapter, que l'hexagone applique à toutes ses frontières.

### 0:40 — Factory et Strategy, avec la démo

**[Clic]** flèche droite. **[Écran 2]** « Factory et Strategy : une horloge que l'on peut remplacer »

> Deuxième problème : le métier a besoin de la date du jour, mais nous voulons l'avancer en démo et la
> figer dans les tests. Strategy : le service reçoit une horloge sans savoir laquelle. Factory : au
> démarrage, la configuration fabrique la bonne selon le contexte. Chloé est en retard, et David doit
> prendre la même voiture demain. Avançons l'horloge d'un jour.

**[Clic]** « Lancer en direct » sur « Avancer l'horloge d'un jour ». **[Pause]**

> Le contrat de David, le numéro 4, est annulé. Nous avons changé d'horloge, pas une ligne du métier.

**[Montrer la console]**

> Et la console montre l'événement : le domaine a publié l'annulation, et un lecteur, à part, prévient
> David.

### 1:40 — Ce que Spring fournit, et ce que nous avons écarté

**[Clic]** « Nos choix », puis flèche droite. **[Écran 3]** « Les patterns que Spring nous fournit… »

> Spring nous en fournit d'autres. Nos filtres héritent d'une classe qui fixe le déroulé : nous écrivons
> une seule étape, c'est Template Method. Le filtre de logs passe la requête au filtre du jeton, qui la
> passe au contrôleur ou l'arrête : une chaîne de responsabilité. Et Transactional place un proxy devant le contrôleur. Nous avons écarté State : une
> classe par état, trop lourd pour des transitions simples.

### 2:20 — Transition

> Tous ces choix ont un point commun : ils rendent le code facile à tester.

### Pour comprendre

```mermaid
classDiagram
    direction LR
    class ContractRepository {
        <<interface>>
    }
    class ContractJpaRepository {
        <<Spring Data>>
    }
    ContractRepository <|.. ContractPersistenceAdapter : implémente
    ContractPersistenceAdapter --> ContractJpaRepository : délègue
    ContractService --> ContractRepository : utilise
```

```mermaid
classDiagram
    direction LR
    class Clock {
        <<abstract>>
    }
    ContractService --> Clock : utilise
    Clock <|-- SystemClock : production
    Clock <|-- DemoClock : démonstration
    Clock <|-- FixedClock : tests
```

| Pattern | Famille | Problème résolu | Où |
|---|---|---|---|
| Adapter | Structure | Brancher Spring Data sur notre interface | `ContractPersistenceAdapter` |
| Factory | Création | Choisir l'horloge selon le contexte | `DomainConfiguration`, `@Profile` |
| Strategy | Comportement | Changer d'horloge sans toucher au métier | `Clock` dans `ContractService` |
| Template Method | Comportement | Écrire une étape d'un filtre sans réécrire le reste | `RequestLoggingFilter`, `ApiTokenFilter` |
| Chain of Responsibility | Comportement | Passer la requête au filtre suivant, ou l'arrêter | `chain.doFilter` : logs, puis jeton |
| Proxy | Structure | Une transaction autour de chaque action | `@Transactional` |
| Singleton | Création | Un seul service pour toute l'application | Les beans Spring |
| State | Comportement | **Écarté** : une classe par état, trop lourd | méthodes `start`, `cancel`… de `Contract` |
| Builder | Création | **Écarté** : nos records se construisent en une ligne | |
| Observer | Comportement | Prévenir le client sans que le métier sache comment | `CustomerNotificationListener` |

**À maîtriser :** slides 49 à 68 du cours ; ADR-018, 023, 026 ; `ContractPersistenceAdapter`,
`DomainConfiguration`, `DemoClock`, `RequestLoggingFilter`, `ApiTokenFilter`, `CustomerNotificationListener`.

### Questions probables

- **Votre Singleton, où est le constructeur privé ?** Il n'y en a pas : Spring garantit une seule instance.
  Avantage : dans les tests, on crée autant de services que l'on veut avec `new`.
- **Strategy et Factory, quelle différence ici ?** Factory choisit et crée l'horloge, une fois, au
  démarrage. Strategy, c'est le service qui s'en sert sans savoir laquelle il a reçue.
- **Pourquoi une horloge injectée ?** Trois règles dépendent de la date : pas de début dans le passé, le
  démarrage du jour, le retard. Avec `LocalDate.now()`, on ne pourrait ni tester demain, ni le montrer.
- **Pourquoi pas State pour le contrat ?** Cinq états, des transitions simples : une méthode par action,
  qui vérifie l'état, suffit.
- **Où est Observer ?** Le domaine publie ses événements de contrat sans savoir qui les écoute ;
  `CustomerNotificationListener` s'y abonne. On peut ajouter un lecteur sans toucher au métier.
- **Pourquoi pas Observer pour la panne elle-même ?** Les contrats écouteraient le véhicule. Nous voulons
  une annulation immédiate, dans la même transaction. Observer sert à prévenir, pas à décider.
- **Le Mapper est-il un pattern ?** Pas du Gang of Four. Le cours le présente avec l'hexagone (slide 45).
- **`DispatcherServlet`, c'est un pattern ?** Oui, hors du cours : *Front Controller*.

---

## Partie 4 — Les tests et le bilan

**L'idée à faire passer :** l'architecture rend le métier testable seul, vite, et sur n'importe quelle date.

### 0:00 — Un test unitaire

**[Écran 1]** « Un test unitaire vérifie une seule chose, dans trois sortes de cas »

> Merci. Les règles vont changer, et chaque changement risque d'en casser une autre : les tests sont
> notre filet. Un test unitaire vérifie une seule classe, ici Period, du 20 au 27 décembre. Comme le
> demande le cours, trois sortes de cas : nominal, plusieurs jours en commun ; limite, le 27 et le 27 se
> chevauchent ; exception, une fin avant le début est refusée. Chaque test suit la même forme : préparer,
> agir, vérifier.

### 0:45 — Le faux repository

**[Clic]** flèche droite. **[Écran 2]** « Tester le métier sans base ni Spring : un faux repository »

> ContractService a besoin d'une base. Mais il ne dépend que d'une interface : dans les tests, nous lui
> donnons un faux, qui range les contrats dans une Map. C'est un mock au sens du cours. Et une horloge
> figée : le test crée le service aujourd'hui, puis demain. Pas de Mockito : nous vérifions le résultat,
> pas les appels.

### 1:30 — La pyramide, et le bilan

**[Clic]** flèche droite. **[Écran 3]** « La pyramide des tests, et ce que nous retenons »

> En tout, 51 tests : 30 unitaires, sans Spring, en une fraction de seconde ; 3 d'architecture ; et 18
> d'intégration, avec Spring et de vraies requêtes HTTP.
>
> Pour conclure : des règles au centre, des patterns choisis pour un problème, et des tests qui le
> vérifient. Il reste à verrouiller un véhicule pendant une réservation, créer de vrais comptes
> utilisateurs, et garder les données : ces deux derniers se traitent dans les adapters, sans toucher aux
> règles. Merci, nous sommes
> prêts pour vos questions.

### Pour comprendre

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

| Niveau | Classes | Nombre | Spring ? | Ce qu'ils prouvent |
|---|---|---|---|---|
| Unitaire | `PeriodTest`, `ContractServiceTest`, `CustomerServiceTest`, `VehicleServiceTest` | 30 | Non | Les règles du métier |
| Architecture | `ArchitectureTest` | 3 | Non | Le sens des dépendances |
| Intégration | `ApiIntegrationTest`, `LocationAutoApiApplicationTests` | 18 | Oui | Le trajet complet et les codes HTTP |

**À maîtriser :** slides 69 à 74 du cours ; ADR-024 ; `PeriodTest`, `ContractServiceTest`,
`InMemoryContractRepository`, `ApiIntegrationTest`.

### Questions probables

- **Pourquoi tester ?** Non-régression : 51 tests rejouent toutes les règles après chaque modification.
  Et les cas limites, comme le 27 et le 27, sont difficiles à vérifier à la main.
- **Pourquoi pas Mockito ?** Il sert surtout à vérifier qu'une méthode a été appelée. Nous vérifions
  l'état du contrat après l'action. Un faux est plus lisible, et il sert à tous les tests.
- **Utilisez-vous Given / When / Then ?** Oui, sous la forme Arrange / Act / Assert : trois blocs séparés
  par une ligne vide. Le nom du test dit la règle, par exemple `refusesAnOverlappingPeriod`.
- **Que vérifie un test d'intégration ?** Le trajet complet : Spring, la base H2, une vraie requête. Par
  exemple, une panne de la Clio annule le contrat d'Alice. Ils sont peu nombreux, car plus lents.
- **Le cours dit de mocker les producteurs en intégration. Vous utilisez H2 ?** H2 est en mémoire,
  recréée à chaque lancement : elle joue ce rôle, sans base externe.
- **Comment testez-vous les événements ?** Un faux écrivain, `RecordingEventPublisher`, garde les
  événements dans une liste : les tests vérifient la confirmation, le rappel de retard (seulement le
  lendemain de la date de fin) et la raison de chaque annulation. En intégration, le test
  attend la notification dans la console, puisque le lecteur est asynchrone.
- **Comment testez-vous le temps qui passe ?** Le service reçoit `Clock.fixed` à la date voulue, puis une
  autre au lendemain.
- **Comment corriger les réservations simultanées ?** En verrouillant le véhicule pendant la vérification :
  le besoin dans un Port OUT, le verrou dans l'adapter de la base.

---

## Avant de commencer

1. Lancer `LocationAutoApiApplication` dans IntelliJ.
2. Dans `location-auto-front`, lancer `python -m http.server 5500 --bind 127.0.0.1`. Ouvrir
   `http://localhost:5500` et vérifier « API connectée ».
3. Cliquer sur « Agrandir le texte » pour le vidéoprojecteur.
4. Lancer une fois les 10 scénarios : ils doivent tous être « Conforme ».
5. Pour la partie 2, préparer la console d'IntelliJ à côté du navigateur, et la vider.

**Afficher les prénoms :** dans `location-auto-front/js/config.js`, compléter la ligne `presenters`, dans
l'ordre des parties.

**Si l'API ne démarre pas :** continuer sur « Nos choix », qui fonctionne sans elle, et décrire ce que
les démos auraient montré.

**Si un lancement échoue :** ne pas s'acharner. Dire ce qui était attendu, et passer à la suite.

## Si l'on dépasse 2 min 30

| Partie | À couper en premier |
|---|---|
| 1 | La phrase sur MCP : elle revient dans les questions |
| 2 | Le premier lancement, la date illisible |
| 3 | Les patterns écartés : ils reviennent dans les questions |
| 4 | La phrase sur Mockito : elle revient dans les questions |
