# Soutenance — le script

Quinze minutes en tout, quatre personnes : **3 min 45 chacune**. Ce document est pour le groupe : il n'est
pas montré.

## Les consignes

Le sujet demande de « présenter et justifier vos choix ». Les consignes précisent trois thèmes, à expliquer
chaque fois avec **le pourquoi et le comment** :

1. l'architecture ;
2. les design patterns ;
3. les tests unitaires.

C'est l'ordre du cours : l'architecture (slides 4 à 48), les design patterns (49 à 68), puis les tests
(69 à 74). La soutenance suit ce plan, et **chaque partie a sa part de technique**.

```mermaid
flowchart LR
    P1["1. Le besoin<br/>et l'architecture"] --> P2["2. Le trajet<br/>d'une requête"]
    P2 --> P3["3. Les design<br/>patterns"]
    P3 --> P4["4. Les tests<br/>et le bilan"]
```

| Partie | Thème | Technique montrée | Démo | Difficulté |
|---|---|---|---|---|
| 1 | Le besoin et l'architecture | Les packages, un port et son adapter, le test d'architecture | — | Moyenne |
| 2 | Le trajet d'une requête | REST, le contrôleur, les mappers | La console | Élevée |
| 3 | Les design patterns | Sept patterns, dans notre code | Avancer l'horloge | **La plus élevée** |
| 4 | Les tests et le bilan | Un test unitaire, le faux repository, un test d'intégration | — | Moyenne à élevée, et la conclusion |

## Le fil commun : du plus simple au plus technique

Dans chaque partie, le premier écran se comprend sans rien connaître au code. Chaque écran répond à une
question que le précédent a fait naître. Chaque choix est présenté avec **ce que nous avons retenu, ce que
nous avons écarté, et pourquoi**.

| Partie | Écran 1 | Écran 2 | Écran 3 | Écran 4 |
|---|---|---|---|---|
| 1 | Le besoin | Les cinq architectures du cours | Les zones de l'hexagone, avec nos classes | La règle de dépendance, en code et par un test |
| 2 | REST : pourquoi, comment | Le contrôleur, en code | Le prix : cinq classes, deux mappers | **Démo** : la console |
| 3 | Un pattern par problème | Adapter | Factory et Strategy, **démo** de l'horloge | Template Method, Chain, Proxy ; les écartés |
| 4 | Pourquoi tester | Un test unitaire | Le faux repository | L'intégration et le bilan |

## Comment lire ce script

- Le texte en citation est **à dire**. Ne le récitez pas mot à mot : gardez les idées et leur ordre,
  avec vos propres mots.
- **[Écran]**, **[Clic]** et **[Pause]** sont des gestes, à ne pas lire.
- Les schémas et les encadrés « Pour comprendre » sont **pour vous**, pas pour le jury.
- Avant chaque lancement, annoncez ce qui va se passer. Le jury sait alors quoi regarder.
- Chaque lancement ouvre « Démo guidée ». Un clic sur **« Nos choix »** ramène à l'écran où l'on était.
- **Chronométrez-vous.** 3 min 45, c'est environ 450 mots dits calmement, moins le temps des démos.

**Qui est qui à l'écran.** Les résultats affichent des numéros et des immatriculations, pas des prénoms :

| Dans le script | À l'écran |
|---|---|
| Le contrat d'Alice, sur la Renault Clio | contrat n°5, AA-111-AA |
| Le contrat de David, sur la Citroën C3 | contrat n°4, CC-333-CC |

---

## Partie 1 — Le besoin et l'architecture

**L'idée à faire passer :** les règles vont bouger, donc on les met au centre, et un test garantit que
rien ne les fait dépendre de la technique.

### 0:00 — Le besoin

**[Écran 1]** « Trois notions, et des règles qui les croisent »

> Bonjour à tous. Nous allons vous présenter notre solution pour la gestion des locations automobiles, en
> trois temps : l'architecture, les design patterns, et les tests. Je commence par l'architecture.
>
> Le métier nous a donné trois notions : des clients, des véhicules, et des contrats qui les relient.
> Trois points de sa demande nous ont guidés. Il dit lui-même qu'il manque des règles : elles vont donc
> bouger. Un retard arrive sans que personne n'agisse : c'est la date qui passe. Et une panne touche à la
> fois le véhicule et plusieurs contrats. Notre priorité : pouvoir changer une règle sans toucher au reste.

### 0:40 — Les cinq architectures du cours

**[Clic]** flèche droite. **[Écran 2]** « Les cinq architectures du cours, et notre choix »

> Le cours présente cinq architectures. Elles ne répondent pas toutes à la même question.
>
> Deux disent comment ranger l'intérieur. En couches, le métier dépend de la couche du dessous, celle qui
> parle à la base. Nous voulions l'inverse : nous avons retenu l'hexagonale.
>
> Les trois autres disent comment communiquer. REST, pour être appelés par le site web : nous l'avons
> retenue, mon collègue la détaille ensuite. L'événementielle publie des messages traités plus tard : une
> réservation attend une réponse immédiate, donc pas maintenant, mais un rappel par e-mail avant la fin
> d'une location s'y prêterait. Et MCP expose l'application à des agents IA : ce n'était pas demandé, ce
> serait une entrée de plus. Ces choix se combinent.

### 1:40 — Les zones de l'hexagone

**[Clic]** flèche droite. **[Écran 3]** « L'hexagone, zone par zone, avec nos classes »

> Voici l'hexagone avec nos classes. Pensez à un appareil en voyage : on garde l'appareil, on change
> d'adaptateur selon le pays. Au centre, l'appareil : le domaine, nos règles, dans Contract, Period et
> ContractService. Autour, les ports, des interfaces Java : les ports IN disent ce que l'application sait
> faire, les ports OUT ce dont le métier a besoin. Dehors, les adapters : le contrôleur et le planificateur
> à gauche, la base à droite. Et la règle : les dépendances vont toujours vers le centre.

### 2:35 — La règle de dépendance, en code

**[Clic]** flèche droite. **[Écran 4]** « La règle de dépendance, dans le code et par un test »

> Concrètement : en haut, l'interface écrite par le métier, « j'ai besoin d'enregistrer des contrats ».
> Elle ne cite ni JPA ni SQL. En dessous, la classe qui parle à la base l'implémente. C'est donc la base
> qui dépend du métier.
>
> Et la règle ne repose pas sur notre vigilance. Un test d'architecture lit les imports du domaine. Si
> quelqu'un y importe Spring, il échoue, et désigne la ligne, comme ici.

### 3:30 — Transition

> Voilà comment l'application est rangée. Suivons maintenant une requête, de l'entrée à la base.

### Pour comprendre

Le sens des dépendances, dans les deux façons de ranger l'intérieur. Une flèche se lit « dépend de » :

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

Dans l'hexagone, la base dépend du métier : c'est elle qui s'adapte à l'interface qu'il définit.

Les cinq architectures du cours (slide 4), rangées selon la question à laquelle elles répondent :

| Question | Architecture | Notre position |
|---|---|---|
| Ranger l'intérieur | **Hexagonale** | Retenue |
| Ranger l'intérieur | En couches | Écartée : le métier dépend de la base |
| Être appelé | **REST** | Retenue : l'entrée web |
| Communiquer par messages | Événementielle | Pas maintenant : elle se brancherait en Adapter OUT |
| Être appelé par une IA | MCP | Non demandée : elle se brancherait en Adapter IN |

Ce que vérifie `ArchitectureTest` : le domaine n'importe que le JDK et lui-même ; un Adapter IN ne voit
jamais un Adapter OUT, et inversement.

**À maîtriser :** slides 4 à 48 du cours ; ADR-001, 002, 008, 009 ; `ArchitectureTest`.

### Questions probables

- **N'est-ce pas trop pour trois notions ?** Pour de la simple saisie, si. Ici, les règles se croisent,
  dépendent du temps et vont évoluer.
- **Pourquoi pas une architecture en couches ?** Elle aurait fonctionné. Mais le métier y dépend de la
  couche du dessous. Comme nos règles vont évoluer, nous avons préféré que la base dépende du métier.
- **Peut-on combiner l'hexagonale et l'événementielle ?** Oui. L'hexagonale range l'intérieur,
  l'événementiel est une façon de communiquer. Un écrivain d'événements serait un Adapter OUT, un lecteur
  un Adapter IN. Nous ne l'avons pas utilisé pour la panne, qui doit annuler les contrats dans la même
  transaction.
- **Et MCP, concrètement ?** Un serveur MCP exposerait des *tools*, par exemple « créer un contrat ». Il
  appellerait le même `CreateContractUseCase` que le contrôleur, avec les mêmes règles.
- **Et les microservices ?** Ils ne sont pas dans le cours. Nous sommes une seule équipe, avec trois
  notions très liées : une panne modifie le véhicule et annule ses contrats, et une seule transaction
  couvre tout. Les frontières de l'hexagone permettraient de découper plus tard.
- **Pourquoi un test d'architecture, et pas une bibliothèque comme ArchUnit ?** Notre besoin tient en
  trois règles sur des imports : une lecture des fichiers suffit, sans dépendance de plus.

---

## Partie 2 — Le trajet d'une requête

**L'idée à faire passer :** l'entrée traduit, elle ne décide pas ; et cette séparation a un prix, que nous
acceptons.

### 0:00 — REST

**[Écran 1]** « Notre entrée est une API REST, au niveau 2 de maturité »

> Merci. Je suis une requête, de l'entrée à la base. Elle arrive par une API REST : elle n'utilise que HTTP
> et JSON, donc n'importe quel client peut nous appeler, sans connaître Java.
>
> Le cours donne cinq règles. L'adresse désigne la ressource : le contrat numéro 4. Le verbe dit
> l'opération : GET pour lire, POST pour créer. Annuler est une action du métier : une adresse « cancel »,
> plutôt qu'une modification du champ état, qui laisserait demander n'importe quel état. La réponse : du
> JSON et un code. Nous n'avons ni les liens ni l'authentification : c'est le niveau 2 de Richardson,
> celui de la plupart des API.

### 0:55 — Le contrôleur, en code

**[Clic]** flèche droite. **[Écran 2]** « Dans le code, l'entrée transmet et traduit, elle ne juge pas »

> Voici le contrôleur. L'annotation Valid vérifie la forme : un champ manquant s'arrête ici, avec un 400.
> Ensuite, il appelle createContractUseCase, une interface du métier, et traduit la réponse. Aucun « si la
> voiture est en panne » ici. En bas, la traduction des refus : le métier lève une exception Java, et
> c'est ici seulement qu'elle devient un code HTTP, en général 409.

### 1:45 — Le prix à payer

**[Clic]** flèche droite. **[Écran 3]** « Notre choix a un prix : une notion, cinq classes »

> Cette séparation a un prix, et nous préférons vous le montrer. Un contrat existe sous trois formes : le
> JSON reçu, l'objet du métier, la ligne en base. Deux mappers traduisent entre elles : une notion, cinq
> classes. En échange, renommer un champ du JSON ne touche ni les règles ni la base. Ici, les règles vont
> changer : nous acceptons ce prix.

### 2:30 — La preuve, avec la console

**[Clic]** flèche droite. **[Écran 4]** « Le trajet se lit dans les logs du serveur ». Console visible.

> Vérifions côté serveur. D'abord, une date illisible.

**[Clic]** « Lancer en direct » sur « Une date illisible ». **[Montrer la console]**

> Refus avant le domaine, réponse 400 : le métier n'a pas été appelé.

**[Clic]** « Nos choix », puis « Un véhicule en panne ». **[Montrer la console]**

> Cette fois, refus du domaine : l'exception devient un 409, et aucune ligne « Enregistrement en base ».

### 3:30 — Transition

> Pour écrire ces classes, nous nous sommes appuyés sur des solutions connues : les design patterns.

### Pour comprendre

Le trajet d'une réservation, et les deux façons de la refuser :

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

REST, au niveau 2 du modèle de maturité de Richardson (slide 15 du cours) :

```mermaid
flowchart BT
    N0["0 : HTTP comme simple tuyau"] --> N1["1 : des ressources"]
    N1 --> N2["2 : des verbes et des codes<br/>notre niveau"]
    N2 --> N3["3 : des liens entre ressources"]
```

| Règle REST (slide 11) | Chez nous | Respectée ? |
|---|---|---|
| 1. L'URI identifie la ressource | `/api/v1/contracts/4` | Oui |
| 2. Le verbe identifie l'opération | `GET` lit, `POST` crée ; `POST /contracts/4/cancel` pour une action | Oui, avec un écart assumé |
| 3. La réponse HTTP représente la ressource | JSON, codes 200, 201, 400, 404, 409 | Oui |
| 4. Les liens relient les ressources | Aucun lien | Non |
| 5. Un jeton d'authentification | Pas d'authentification | Non |

**Console attendue pour le véhicule en panne** (la ligne `demo/reset` vient du rechargement des données) :

```
Requête reçue : POST /api/v1/demo/reset
Réponse envoyée : 204
Requête reçue : POST /api/v1/contracts
Refus du domaine : VehicleUnavailableException traduite en 409
Réponse envoyée : 409
```

**À maîtriser :** slides 10 à 17 du cours (REST) ; ADR-005, 009, 016, 019, 022 ; `ContractController`,
`RestExceptionHandler`, `ContractRestMapper`, `ContractPersistenceMapper`.

### Questions probables

- **Quelle différence entre un port et un adapter ?** Le port est une interface : il dit ce qu'il faut
  faire. L'adapter est une classe : il dit comment, avec une technologie précise.
- **Comment Spring relie-t-il tout cela ?** `DomainConfiguration` crée les services du domaine et leur
  donne les adapters. Elle assemble, elle ne contient aucune règle.
- **Qui reçoit vraiment la requête ?** Tomcat, intégré à Spring Boot, puis `DispatcherServlet`, l'unique
  servlet de Spring, qui choisit la méthode du contrôleur d'après l'adresse et le verbe.
- **`/cancel` dans une adresse, est-ce bien REST ?** C'est un écart assumé : annuler est une action du
  métier, pas la modification d'un champ. Avec `PATCH` sur l'état, l'appelant pourrait demander
  n'importe quel état, par exemple faire revenir un contrat terminé en attente.
- **Pourquoi pas de `PUT` ni de `DELETE` ?** Le sujet ne demande ni de modifier ni de supprimer un client
  ou un véhicule. Nous n'ouvrons pas de route sans besoin.
- **Pourquoi pas le niveau 3, avec des liens ?** Il servirait à un client qui découvre l'API en la
  parcourant. Notre front connaît déjà les adresses.
- **Pourquoi `/api/v1` ?** Le `v1` permet de publier un jour une version 2, sans casser les clients
  existants. Le cours l'utilise aussi (slide 12).
- **Pourquoi la transaction est-elle sur le contrôleur ?** Une panne modifie un véhicule et plusieurs
  contrats : tout doit réussir ou échouer ensemble. Le domaine ne connaît pas Spring.
- **Une date de fin avant le début donne quel code ?** 400, comme un début dans le passé. C'est le domaine
  qui refuse, mais la demande est incorrecte en elle-même. Le champ `code` de la réponse le précise.
- **Pourquoi des records pour les DTO ?** Ils ne font que transporter des données qui ne changent pas : le
  record génère le constructeur et les accesseurs.

---

## Partie 3 — Les design patterns

**L'idée à faire passer :** nous sommes partis de nos problèmes pour choisir un pattern, pas l'inverse.

### 0:00 — Un pattern par problème

**[Écran 1]** « Un pattern pour chaque problème »

> Merci. Un design pattern, c'est une solution connue et éprouvée à un problème qui revient souvent. On
> les range en trois familles : la création des objets, leur structure, et leur comportement.
>
> Nous ne sommes pas partis du catalogue, mais de nos problèmes. Ce tableau en montre six, avec le pattern
> retenu et la classe où le trouver.

### 0:35 — Adapter

**[Clic]** flèche droite. **[Écran 2]** « Adapter : rendre une bibliothèque compatible avec notre interface »

> Le premier, de la famille structure : Adapter. Spring Data nous fournit ContractJpaRepository, qui sait
> parler à la base, mais ne connaît pas notre interface. ContractPersistenceAdapter implémente notre
> interface et délègue à la bibliothèque, en traduisant au passage. C'est le même mot que dans « Adapter
> OUT » : l'hexagone applique ce pattern à toutes ses frontières.

### 1:15 — Factory et Strategy, avec la démo

**[Clic]** flèche droite. **[Écran 3]** « Factory et Strategy : une horloge que l'on peut remplacer »

> Deuxième problème : le métier a besoin de la date du jour. Mais en démo, nous voulons avancer le temps,
> et dans les tests, le figer. Strategy, de la famille comportement : ContractService reçoit une horloge
> et s'en sert sans savoir laquelle. Factory, de la famille création : au démarrage, la configuration
> fabrique la bonne horloge selon le contexte. Voyons-le : Chloé devait rendre sa voiture hier, elle est
> en retard, et David doit la prendre demain. Nous avançons l'horloge d'un jour.

**[Clic]** « Lancer en direct » sur « Avancer l'horloge d'un jour ». **[Pause]**

> Nous sommes demain. La voiture n'est pas rendue, donc le contrat de David, le numéro 4, est annulé. Nous
> avons changé d'horloge, pas une ligne du métier.

### 2:35 — Ce que Spring fournit, et ce que nous avons écarté

**[Clic]** « Nos choix », puis flèche droite. **[Écran 4]** « Les patterns que Spring nous fournit… »

> Certains patterns, Spring nous les fournit. Pour écrire chaque requête dans les logs, nous héritons
> d'une classe de Spring qui fixe le déroulé : c'est Template Method, nous ne remplissons qu'une étape. Et
> chain.doFilter passe la requête au maillon suivant : une chaîne de responsabilité. L'annotation
> Transactional fait placer un proxy devant le contrôleur, qui ouvre et valide la transaction.
>
> Nous en avons aussi écarté. State aurait demandé une classe par état du contrat : cinq classes pour des
> transitions simples. Une méthode par action, qui vérifie l'état, suffit.

### 3:30 — Transition

> Tous ces choix ont un point commun : ils rendent le code facile à tester. C'est la dernière partie.

### Pour comprendre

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
    ContractRepository <|.. ContractPersistenceAdapter : implémente
    ContractPersistenceAdapter --> ContractJpaRepository : délègue
    ContractService --> ContractRepository : utilise
```

**Adapter :** le service ne voit que l'interface. L'adapter la relie à une bibliothèque qui l'ignorait.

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

**Strategy :** trois horloges interchangeables. **Factory :** `DomainConfiguration` et le profil Spring
choisissent laquelle créer. `SystemClock` et `FixedClock` désignent ce que renvoient
`Clock.systemDefaultZone()` et `Clock.fixed(…)` ; seule `DemoClock` est une classe à nous.

```mermaid
classDiagram
    direction LR
    class OncePerRequestFilter {
        <<Spring>>
        doFilter() le déroulé, fixé
        doFilterInternal() l'étape à écrire
    }
    OncePerRequestFilter <|-- RequestLoggingFilter
```

**Template Method :** Spring écrit le déroulé, nous écrivons une étape.

| Pattern | Famille | Problème résolu | Où |
|---|---|---|---|
| Adapter | Structure | Brancher Spring Data sur notre interface | `ContractPersistenceAdapter` |
| Factory | Création | Choisir l'horloge selon le contexte | `DomainConfiguration`, `@Profile` |
| Strategy | Comportement | Changer d'horloge sans toucher au métier | `Clock` dans `ContractService` |
| Template Method | Comportement | Écrire une étape d'un filtre sans réécrire le reste | `RequestLoggingFilter` |
| Chain of Responsibility | Comportement | Passer la requête au filtre suivant | `chain.doFilter` |
| Proxy | Structure | Une transaction autour de chaque action | `@Transactional` |
| Singleton | Création | Un seul service pour toute l'application | Les beans Spring |
| State | Comportement | **Écarté** : une classe par état, trop lourd | méthodes `start`, `cancel`… de `Contract` |
| Builder | Création | **Écarté** : nos records se construisent en une ligne | |
| Observer | Comportement | **Pas utilisé** : il viendrait avec des événements | |

**À maîtriser :** slides 49 à 68 du cours ; ADR-018, 023 ; `ContractPersistenceAdapter`,
`DomainConfiguration`, `DemoClock`, `RequestLoggingFilter`.

### Questions probables

- **Votre Singleton, où est le constructeur privé ?** Il n'y en a pas : c'est Spring qui garantit une seule
  instance par application. Avantage : dans les tests, on peut créer autant de services que l'on veut,
  avec un simple `new`.
- **Strategy et Factory, quelle différence ici ?** Factory choisit et crée l'horloge, une fois, au
  démarrage. Strategy, c'est le service qui s'en sert sans savoir laquelle il a reçue.
- **Où est la Factory exactement ?** `DomainConfiguration` fabrique l'horloge système hors du profil
  `demo` ; avec ce profil, Spring crée `DemoClock`. Le reste du code ne voit qu'une `Clock`.
- **Pourquoi pas le pattern State pour le contrat ?** Cinq états, des transitions simples. Une classe par
  état ajouterait cinq classes. Si chaque état avait des comportements très différents, nous y passerions.
- **Pourquoi pas Observer pour la panne ?** Il faudrait que les contrats écoutent le véhicule. Nous
  voulons une annulation immédiate, dans la même transaction : un appel direct est plus simple.
- **Le Mapper est-il un pattern ?** Ce n'est pas un pattern du Gang of Four. Le cours le présente avec
  l'hexagone (slide 45) : il traduit entre deux modèles.
- **`DispatcherServlet`, c'est un pattern ?** Oui, hors du cours : *Front Controller*, un point d'entrée
  unique qui distribue chaque requête au bon contrôleur.
- **Proxy, comment le voir ?** Dans le débogueur, la classe du contrôleur injecté porte un nom qui contient
  `$$SpringCGLIB` : c'est le proxy.

---

## Partie 4 — Les tests et le bilan

**L'idée à faire passer :** l'architecture rend le métier testable seul, vite, et sur n'importe quelle date.

### 0:00 — Pourquoi tester

**[Écran 1]** « Pourquoi tester : pour changer une règle sans crainte »

> Merci. Le métier nous a prévenus : les règles vont changer, et chaque changement risque d'en casser une
> autre. Après chaque modification, 39 tests rejouent toutes les règles, y compris des cas limites
> difficiles à vérifier à la main. Ils sont rangés en pyramide : en bas, 25 tests unitaires du métier,
> sans Spring, en une fraction de seconde. En haut, peu de tests d'intégration, plus lents.

### 0:40 — Un test unitaire

**[Clic]** flèche droite. **[Écran 2]** « Un test unitaire vérifie une seule chose, dans trois sortes de cas »

> Un test unitaire vérifie une seule classe. Ici, Period, une période du 20 au 27 décembre. Comme le
> recommande le cours, trois sortes de cas. Nominal : plusieurs jours en commun, les périodes se
> chevauchent. Limite : un seul jour en commun suffit, le 27 et le 27. Exception : une fin avant le début
> est refusée.

### 1:25 — Le faux repository

**[Clic]** flèche droite. **[Écran 3]** « Tester le métier sans base ni Spring : un faux repository »

> Mais ContractService a besoin d'une base. Comment le tester seul ? Grâce à l'architecture : il ne dépend
> que d'une interface. Dans les tests, nous lui donnons une fausse implémentation, qui range les contrats
> dans une Map : c'est ce que le cours appelle un mock. Et pour le temps, une horloge figée : le test crée
> le service aujourd'hui, puis demain. Nous n'avons pas pris Mockito : nous vérifions le résultat, pas les
> appels.

### 2:25 — L'intégration et le bilan

**[Clic]** flèche droite. **[Écran 4]** « Les tests d'intégration, et ce que nous retenons »

> Les tests d'intégration démarrent Spring et la base, et envoient de vraies requêtes. Ici : on déclare la
> Clio en panne, et le contrat d'Alice, le numéro 5, est annulé. Au total, 39 tests, tous verts.
>
> Pour conclure. Les règles sont au centre, sans dépendance au web ni à la base. Chaque pattern résout un
> problème précis. Et les tests vérifient le métier seul, sur n'importe quelle date. Il reste à verrouiller
> un véhicule pendant une réservation, à authentifier les utilisateurs et à garder les données : ces deux
> derniers points se traitent dans les adapters, sans toucher aux règles.
>
> Merci de votre attention. Nous sommes prêts à répondre à vos questions.

### Pour comprendre

Le même port, deux implémentations : la vraie en production, la fausse dans les tests.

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
| Unitaire | `PeriodTest`, `ContractServiceTest`, `CustomerServiceTest`, `VehicleServiceTest` | 25 | Non | Les règles du métier |
| Architecture | `ArchitectureTest` | 3 | Non | Le sens des dépendances (présenté en partie 1) |
| Intégration | `ApiIntegrationTest`, `LocationAutoApiApplicationTests` | 11 | Oui | Le trajet complet et les codes HTTP |

Les trois sortes de cas du cours (slide 71), dans `PeriodTest` :

| Cas | Test | Ce qu'il vérifie |
|---|---|---|
| Nominal | `overlapsWhenPeriodsShareSeveralDays` | Plusieurs jours en commun : chevauchement |
| Limite | `overlapsWhenPeriodsShareOnlyOneDay`, `doesNotOverlapWhenPeriodsFollowEachOther` | Le 27 et le 27 se chevauchent ; le 27 et le 28, non |
| Exception | `refusesAnEndBeforeTheStart` | Une fin avant le début lève `InvalidPeriodException` |

**À maîtriser :** slides 69 à 74 du cours ; ADR-024 ; `ContractServiceTest`, `InMemoryContractRepository`,
`ApiIntegrationTest`.

### Questions probables

- **Vos tests unitaires utilisent-ils des mocks ?** Oui, écrits à la main : `InMemoryContractRepository`
  implémente le port OUT avec une `Map`. Au sens du cours, il se fait passer pour la base.
- **Pourquoi pas Mockito ?** Mockito sert surtout à vérifier qu'une méthode a été appelée. Nous vérifions
  le résultat : l'état du contrat après l'action. Un faux est plus lisible, et il sert à tous les tests.
- **Le cours dit de mocker les producteurs en intégration. Vous utilisez H2 ?** H2 est une base en
  mémoire, recréée à chaque lancement : elle joue ce rôle. Les tests ne dépendent d'aucune base externe et
  se rejouent à l'infini.
- **Comment testez-vous le temps qui passe ?** Le service reçoit une `Clock`. Le test lui donne
  `Clock.fixed` à la date voulue, puis une autre au lendemain.
- **Vos noms de tests ne suivent pas `acceptNominalTest` ?** Nous nommons le test par la règle vérifiée,
  par exemple `refusesAnOverlappingPeriod`. On lit la règle sans ouvrir le code.
- **Comment corriger les réservations simultanées ?** En verrouillant le véhicule pendant la vérification.
  Le besoin s'exprime dans un Port OUT, le verrou se pose dans l'adapter de la base.
- **Les boutons de démo existent-ils en production ?** Non, seulement avec le profil `demo`. Un test le
  vérifie : `LocationAutoApiApplicationTests`.
- **Et si on réserve pour aujourd'hui, en pleine journée ?** Le contrat reste en attente jusqu'au passage
  de la nuit. C'est une limite connue : un bouton du vendeur, à la remise des clés, la lèverait.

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

**Si l'API ne démarre pas :** continuer sur « Nos choix », qui fonctionne sans elle, et montrer les tests
dans IntelliJ.

**Si un lancement échoue :** ne pas s'acharner. Dire ce qui était attendu, et passer à la suite.

## Si l'on dépasse 3 min 45

| Partie | À couper en premier |
|---|---|
| 1 | L'image de l'adaptateur de voyage, à l'écran 3 |
| 2 | Le deuxième lancement, le véhicule en panne |
| 3 | Les patterns écartés, à l'écran 4 : ils reviennent dans les questions |
| 4 | La phrase sur Mockito : elle revient dans les questions |

On coupe du texte, jamais la seule démonstration d'une partie.
