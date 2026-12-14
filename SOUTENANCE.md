# Soutenance — le script

Quatre personnes, cinq minutes chacune. Ce document est pour le groupe : il n'est pas montré.

## Les consignes

Le sujet demande de « présenter et justifier vos choix ». Les consignes précisent trois thèmes, à expliquer
chaque fois avec **le pourquoi et le comment** :

1. l'architecture ;
2. les design patterns ;
3. les tests unitaires.

C'est exactement l'ordre du cours : l'architecture (slides 39 à 48), les design patterns (49 à 68), puis
les tests (69 à 74). La soutenance suit ce plan.

```mermaid
flowchart LR
    P1["1. L'architecture<br/>pourquoi"] --> P2["2. L'architecture<br/>comment"]
    P2 --> P3["3. Les design<br/>patterns"]
    P3 --> P4["4. Les tests<br/>et le bilan"]
```

| Partie | Thème | Difficulté | Pourquoi |
|---|---|---|---|
| 1 | L'architecture : pourquoi | Moyenne | Peu de code, mais elle pose l'argument principal |
| 2 | L'architecture : comment | Élevée | Du code, trois lancements avec la console |
| 3 | Les design patterns | **La plus élevée** | Sept patterns à connaître, et les questions les plus pointues |
| 4 | Les tests et le bilan | Moyenne à élevée | Du code de test, puis la conclusion |

## Le fil commun : du plus simple au plus technique

Dans chaque partie, le premier écran se comprend sans rien connaître au code. Chaque écran répond à une
question que le précédent a fait naître. Chaque choix est présenté avec **ce que nous avons retenu, ce que
nous avons écarté, et pourquoi**.

| Partie | Écran 1 | Écran 2 | Écran 3 | Écran 4 | Écran 5 |
|---|---|---|---|---|---|
| 1 | Le besoin | Les règles à protéger | L'idée simple : l'adaptateur | Trois architectures comparées | Le prix à payer |
| 2 | Les zones de l'hexagone | Le port et l'adapter, en code | REST : pourquoi, comment | Le contrôleur, en code | **Démo** : la console |
| 3 | Un pattern par problème | Adapter | Factory et Strategy | **Démo** : changer d'horloge | Template Method, Chain, Proxy ; les écartés |
| 4 | Pourquoi tester | Un test unitaire | Le faux repository | Intégration et architecture | Le bilan |

## Comment lire ce script

- Le texte en citation est **à dire**. Ne le récitez pas mot à mot : gardez les idées et leur ordre,
  avec vos propres mots.
- **[Écran]**, **[Clic]** et **[Pause]** sont des gestes, à ne pas lire.
- Les schémas et les encadrés « Pour comprendre » sont **pour vous**, pas pour le jury.
- Avant chaque lancement, annoncez ce qui va se passer. Le jury sait alors quoi regarder.
- Chaque lancement ouvre « Démo guidée ». Un clic sur **« Nos choix »** ramène à l'écran où l'on était.

**Qui est qui à l'écran.** Les résultats affichent des numéros et des immatriculations, pas des prénoms :

| Dans le script | À l'écran |
|---|---|
| Le contrat d'Alice, sur la Renault Clio | contrat n°5, AA-111-AA |
| Le contrat de David, sur la Citroën C3 | contrat n°4, CC-333-CC |
| Le contrat d'Emma, sur la Toyota Yaris | contrat n°7, DD-444-DD |

---

## Partie 1 — L'architecture : pourquoi

**L'idée à faire passer :** les règles vont bouger, donc on les protège, et on accepte d'en payer le prix.

### 0:00 — Le besoin

**[Écran 1]** « Trois notions, et des règles qui les croisent »

> Bonjour à tous. Nous allons vous présenter notre solution pour la gestion des locations automobiles, en
> trois temps : l'architecture, les design patterns, et les tests. Je commence par le pourquoi de notre
> architecture.
>
> Le métier nous a donné trois notions : des clients, des véhicules, et des contrats qui les relient.
> Trois points de sa demande nous ont marqués. Il dit lui-même qu'il manque sûrement des règles : elles vont
> donc bouger. Un retard arrive sans que personne n'agisse. Et on nous demande un modèle facile à faire
> évoluer.

### 0:45 — Les règles à protéger

**[Clic]** flèche droite. **[Écran 2]** « Avant d'accepter une location, le métier pose quatre questions »

> Voici ce que fait le métier avant d'accepter une location : quatre questions, posées dans l'ordre. Au
> premier « non », on refuse. S'y ajoutent le temps, qui fait passer un contrat en retard, et les pannes,
> qui annulent des contrats. Ces règles croisent les trois notions, et ce sont elles qui vont changer.
> Notre priorité est donc de pouvoir les modifier sans toucher au reste.

### 1:30 — L'idée, sans technique

**[Clic]** flèche droite. **[Écran 3]** « Nos règles ignorent d'où vient la demande… »

> Pour y arriver, pensez à un appareil que vous emportez en voyage. Vous ne changez pas l'appareil selon le
> pays, vous changez l'adaptateur. Ici, l'appareil, ce sont nos règles. À gauche, ce qui pose une
> question : le site web ou un planificateur. À droite, ce qui garde la réponse : la base. Si un jour nous
> changeons de base, nous changeons l'adaptateur, pas les règles.

### 2:15 — La comparaison

**[Clic]** flèche droite. **[Écran 4]** « Nous avons comparé trois architectures »

> Cette idée porte un nom : l'architecture hexagonale. Avant de la retenir, nous l'avons comparée.
>
> L'architecture en couches demande moins de classes, et elle aurait fonctionné. Mais le métier y dépend de
> la couche du dessous, celle qui parle à la base. Nous avons préféré l'inverse : que la base dépende du
> métier.
>
> Les microservices découpent l'application en plusieurs. Or nos règles croisent les trois notions : une
> panne annule des contrats. Il faudrait passer par le réseau, là où un appel Java suffit.

### 3:20 — Le prix à payer

**[Clic]** flèche droite. **[Écran 5]** « Notre choix a un prix : une notion, cinq classes »

> Ce choix a un prix, et nous préférons vous le montrer. Un contrat existe sous trois formes : ce que le
> site envoie, ce que le métier manipule, ce que la base range. Entre elles, il faut des traducteurs. Une
> seule notion, cinq classes.
>
> En échange, renommer un champ du site ne touche ni les règles ni la base. Pour un simple écran de saisie,
> ce prix serait trop élevé. Ici, les règles vont changer : nous l'acceptons.

### 4:20 — Transition

> Voilà pour le pourquoi. Voyons maintenant comment c'est construit.

### Pour comprendre

Le sens des dépendances, dans les deux architectures comparées. Une flèche se lit « dépend de » :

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

**À maîtriser :** ADR-001, 002, 009.

### Questions probables

- **N'est-ce pas trop pour trois notions ?** Pour de la simple saisie, si. Ici, les règles se croisent,
  dépendent du temps et vont évoluer.
- **Pourquoi pas une architecture en couches ?** Elle aurait fonctionné. Mais le métier y dépend de la
  couche du dessous. Comme nos règles vont évoluer, nous avons préféré que la base dépende du métier.
- **Pourquoi pas des microservices ?** Nous sommes une seule équipe, avec trois notions très liées. Une
  panne modifie le véhicule et annule ses contrats : aujourd'hui, une seule transaction couvre tout.
- **Et REST ?** Nous l'utilisons : c'est notre entrée. REST définit comment on appelle l'application, pas
  comment on range les règles. Elle est présentée en partie 2.
- **Et l'architecture événementielle ? Peut-on la combiner avec l'hexagonale ?** Oui. L'hexagonale organise
  l'intérieur, l'événementiel est une façon de communiquer. Un écrivain d'événements serait un Adapter
  OUT, un lecteur un Adapter IN. Nous ne l'avons pas utilisée pour la panne, qui doit annuler les contrats
  dans la même transaction. Pour prévenir un client par e-mail, ce serait le bon choix.
- **Et MCP ?** Il expose une application à des agents IA. Ce n'est pas demandé, mais ce serait une entrée
  de plus.

### Pour bien répondre sur les autres architectures

Le cours en présente cinq : REST, événementielle, MCP, en couches et hexagonale (slide 4). **Les
microservices n'y sont pas** : c'est nous qui les avons ajoutés à la comparaison.

**La phrase qui résume tout :** REST, les événements et MCP sont des façons de communiquer avec
l'application. Pour organiser l'intérieur, le vrai choix était entre les couches et l'hexagonale.

| | En couches | Hexagonale |
|

---

## Partie 2 — L'architecture : comment

**L'idée à faire passer :** les dépendances vont vers le centre ; l'entrée et la sortie traduisent, elles
ne décident pas.

### 0:00 — Les zones

**[Écran 1]** « L'hexagone, zone par zone, avec nos classes »

> Merci. Je vais vous montrer comment l'architecture est construite. Au centre, en jaune, le domaine : nos
> règles, dans les classes Contract, Period et ContractService. Autour, les ports : des interfaces Java. Les
> ports IN disent ce que l'application sait faire, par exemple créer un contrat. Les ports OUT disent ce dont
> le métier a besoin, par exemple enregistrer un contrat. À l'extérieur, les adapters : le contrôleur REST
> et le planificateur à gauche, l'accès à la base à droite. Enfin, l'application assemble le tout au
> démarrage.
>
> Une seule règle : les dépendances vont toujours vers le centre.

### 0:55 — Le port et l'adapter, en code

**[Clic]** flèche droite. **[Écran 2]** « Dans le code, c'est la base qui s'adapte au métier »

> Voici comment on obtient ce sens. En haut, une interface écrite par le métier : j'ai besoin de retrouver
> des contrats et d'en enregistrer. Elle ne cite aucune technologie, ni JPA ni SQL. En bas, la classe qui
> parle à la base : elle implémente cette interface. C'est donc la base qui dépend du métier.

### 1:35 — REST

**[Clic]** flèche droite. **[Écran 3]** « Notre entrée est une API REST, au niveau 2 de maturité »

> Notre entrée est une API REST. REST n'est pas une concurrente de l'hexagone : elle dit comment on appelle
> l'application de l'extérieur, l'hexagone dit comment on l'organise à l'intérieur. Nous l'avons choisie
> parce qu'elle n'utilise que HTTP et JSON : n'importe quel client peut nous appeler, sans connaître Java.
>
> Le cours donne cinq règles. L'adresse désigne la ressource : le contrat numéro 4. Le verbe dit
> l'opération : GET pour lire, POST pour créer. La réponse dit le résultat : du JSON et un code. Une
> exception assumée : annuler est une action du métier, donc une adresse « cancel », et pas une
> modification du champ état, sinon on pourrait demander n'importe quel état. Les deux dernières règles,
> les liens et le jeton d'authentification, nous ne les avons pas encore. Cela nous place au niveau 2 du
> modèle de Richardson, celui de la plupart des API.

### 2:10 — Le contrôleur, en code

**[Clic]** flèche droite. **[Écran 4]** « Dans le code, l'entrée transmet et traduit, elle ne juge pas »

> Voici notre entrée. L'annotation Valid vérifie la forme : une date illisible s'arrête ici, avec un code
> 400. Ensuite, le contrôleur appelle createContractUseCase, une interface du métier, et traduit la
> réponse. Aucun « si la voiture est en panne » ici. En bas, la traduction des refus : le métier lève une
> exception Java, et c'est ici seulement qu'elle devient un code HTTP : 409 en général, 404 si l'objet
> est introuvable, 400 si les dates sont incohérentes.

### 3:00 — La preuve, avec la console

**[Clic]** flèche droite. **[Écran 5]** « Le trajet se lit dans les logs du serveur ». Console visible.

> Vérifions côté serveur. D'abord, une date illisible.

**[Clic]** « Lancer en direct » sur « Une date illisible ». **[Montrer la console]**

> Refus avant le domaine, réponse 400. Le métier n'a pas été appelé.

**[Clic]** « Nos choix », puis « Un véhicule en panne ». **[Montrer la console]**

> Cette fois, refus du domaine : l'exception est traduite en 409, et aucune ligne « Enregistrement en
> base ».

**[Clic]** « Nos choix », puis « Une réservation valide ». **[Montrer la console]**

> Enfin, une réservation valide : l'enregistrement en base, puis la réponse 201.

### 4:40 — Transition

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

**À maîtriser :** slides 10 à 17 du cours (REST) ; ADR-005, 009, 016, 019, 022 ; `ContractController`, `RestExceptionHandler`,
`ContractPersistenceAdapter`, `DomainConfiguration`.

### Questions probables

- **Quelle différence entre un port et un adapter ?** Le port est une interface : il dit ce qu'il faut
  faire. L'adapter est une classe : il dit comment, avec une technologie précise.
- **Pourquoi les ports sont-ils dans le domaine ?** Parce que c'est le domaine qui exprime son besoin.
  S'ils étaient rangés avec la base, le métier dépendrait d'elle.
- **Comment Spring relie-t-il tout cela ?** `DomainConfiguration` crée les services du domaine et leur
  donne les adapters. Elle assemble, elle ne contient aucune règle.
- **Êtes-vous vraiment REST ?** Oui, au niveau 2 de Richardson : des ressources, des verbes et des
  codes HTTP. Il nous manque les liens dans les réponses (niveau 3) et l'authentification.
- **`/cancel` dans une adresse, est-ce bien REST ?** C'est un écart assumé : annuler est une action du
  métier, pas la modification d'un champ. Avec `PATCH` sur l'état, l'appelant pourrait demander
  n'importe quel état, par exemple faire revenir un contrat terminé en attente.
- **Pourquoi pas de `PUT` ni de `DELETE` ?** Le sujet ne demande ni de modifier ni de supprimer un client
  ou un véhicule. Nous n'ouvrons pas de route sans besoin.
- **Pourquoi pas le niveau 3, avec des liens ?** Il servirait à un client qui découvre l'API en la
  parcourant. Notre front connaît déjà les adresses : ces liens ne lui apporteraient rien aujourd'hui.
- **Pourquoi `/api/v1` ?** Le `v1` permet de publier un jour une version 2, sans casser les clients
  existants. Le cours l'utilise aussi (slide 12).
- **Pourquoi la transaction est-elle sur le contrôleur ?** Une panne modifie un véhicule et plusieurs
  contrats : tout doit réussir ou échouer ensemble. Le domaine ne connaît pas Spring, et une transaction
  par enregistrement laisserait une panne à moitié traitée.
- **Une date de fin avant le début donne quel code ?** 400, comme un début dans le passé. C'est bien le
  domaine qui refuse, mais la demande est incorrecte en elle-même. Le champ `code` de la réponse indique
  que le refus vient du domaine.
- **Pourquoi le nom de l'exception dans les logs, et pas son message ?** Le message peut contenir un numéro
  de permis, qui est une donnée personnelle.

---

## Partie 3 — Les design patterns

**L'idée à faire passer :** nous sommes partis de nos problèmes pour choisir un pattern, pas l'inverse.

### 0:00 — Un pattern par problème

**[Écran 1]** « Un pattern pour chaque problème »

> Merci. Un design pattern, c'est une solution connue et éprouvée à un problème qui revient souvent. Le
> livre du « Gang of Four » les range en trois familles : la création des objets, leur structure, et leur
> comportement.
>
> Nous n'avons pas pris le catalogue pour en placer le plus possible. Nous sommes partis de nos problèmes.
> Ce tableau en montre six, avec le pattern retenu et la classe où le trouver. Je vais détailler les plus
> importants.

### 0:50 — Adapter

**[Clic]** flèche droite. **[Écran 2]** « Adapter : rendre une bibliothèque compatible avec notre interface »

> Le premier vient de la famille structure : Adapter. Le problème : Spring Data nous fournit
> ContractJpaRepository, qui sait parler à la base. Mais il ne connaît pas notre interface, et il manipule
> des entités, pas nos contrats.
>
> La solution : une classe, ContractPersistenceAdapter, qui implémente notre interface et délègue à la
> bibliothèque, en traduisant au passage. C'est le même mot que dans « Adapter OUT » : l'hexagone généralise
> ce pattern à toute l'application.

### 1:40 — Factory et Strategy

**[Clic]** flèche droite. **[Écran 3]** « Factory et Strategy : une horloge que l'on peut remplacer »

> Deuxième problème : le métier a besoin de la date du jour. Mais en démonstration, nous voulons avancer
> le temps, et dans les tests, le figer.
>
> Nous combinons deux patterns. Strategy, de la famille comportement : ContractService reçoit une horloge
> et s'en sert, sans savoir laquelle c'est. Les trois horloges sont interchangeables. Et Factory, de la
> famille création : au démarrage, la configuration fabrique la bonne horloge selon le contexte. Le code
> montre celle de production ; en démonstration, c'est DemoClock.

### 2:35 — La preuve : changer d'horloge

**[Clic]** flèche droite. **[Écran 4]** « Changer de stratégie en direct : demain, dès aujourd'hui »

> Voyons-le en direct. Emma a réservé une voiture pour aujourd'hui. Nous lançons le planificateur.

**[Clic]** « Lancer en direct » sur « Les contrats du jour démarrent ». **[Pause]**

> Son contrat, le numéro 7, démarre. Maintenant, nous avançons l'horloge d'un jour.

**[Clic]** « Nos choix », puis « Lancer en direct » sur « Un retard annule le contrat suivant ». **[Pause]**

> Nous sommes demain. Chloé n'a pas rendu sa voiture, et le contrat de David, le numéro 4, est annulé. Nous
> avons changé d'horloge, pas une ligne du métier.

### 3:40 — Ce que Spring fournit, et ce que nous avons écarté

**[Clic]** « Nos choix », puis flèche droite. **[Écran 5]** « Les patterns que Spring nous fournit… »

> Certains patterns, Spring nous les fournit. Pour écrire chaque requête dans les logs, nous héritons
> d'une classe de Spring qui fixe le déroulé : c'est Template Method. Nous ne remplissons qu'une étape. Et
> chain.doFilter passe la requête au maillon suivant : c'est une chaîne de responsabilité. Enfin,
> l'annotation Transactional fait placer par Spring un proxy devant le contrôleur, qui ouvre et valide la
> transaction.
>
> Nous en avons aussi écarté. State aurait demandé une classe par état du contrat : cinq classes pour des
> transitions simples. Une méthode par action, qui vérifie l'état, suffit.

### 4:45 — Transition

> Tous ces choix ont un point commun : ils rendent le code facile à tester. C'est la dernière partie.

### Pour comprendre

Les trois patterns principaux, en diagrammes de classes.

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

**À maîtriser :** slides 49 à 68 du cours ; `ContractPersistenceAdapter`, `DomainConfiguration`,
`DemoClock`, `RequestLoggingFilter`.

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
- **Proxy, comment le voir ?** Dans le débogueur, la classe du contrôleur injecté porte un nom qui contient
  `$$SpringCGLIB` : c'est le proxy.

---

## Partie 4 — Les tests et le bilan

**L'idée à faire passer :** l'architecture rend le métier testable seul, vite, et sur n'importe quelle date.

### 0:00 — Pourquoi tester

**[Écran 1]** « Pourquoi tester : pour changer une règle sans crainte »

> Merci. Le métier nous a prévenus : les règles vont changer. Et chaque changement risque d'en casser une
> autre. Les tests sont notre filet de sécurité : après chaque modification, 39 tests rejouent toutes les
> règles. Ils vérifient aussi des cas limites, difficiles à tester à la main. Et leur nom documente la
> règle.
>
> Ils sont rangés en pyramide : en bas, 25 tests unitaires du métier, sans Spring, qui tournent en une
> fraction de seconde. En haut, peu de tests d'intégration, plus lents.

### 0:55 — Un test unitaire

**[Clic]** flèche droite. **[Écran 2]** « Un test unitaire vérifie une seule chose, dans trois sortes de cas »

> Un test unitaire vérifie une seule classe. Ici, Period, une période du 20 au 27 décembre. Comme le
> recommande le cours, nous testons trois sortes de cas. Le cas nominal : deux périodes avec plusieurs jours
> en commun se chevauchent. Le cas limite : un seul jour en commun suffit, le 27 et le 27. Et le cas
> d'exception : une fin avant le début est refusée.

### 1:45 — Le faux repository

**[Clic]** flèche droite. **[Écran 3]** « Tester le métier sans base ni Spring : un faux repository »

> Mais ContractService a besoin d'une base. Comment le tester seul ? Grâce à l'architecture : il ne dépend
> que d'une interface. Dans les tests, nous lui donnons une fausse implémentation, qui range les contrats
> dans une simple Map. Le cours appelle cela un mock. Le service ne voit pas la différence.
>
> Et pour le temps, nous lui donnons une horloge figée. Pour tester un retard, le test crée le service à la
> date d'aujourd'hui, puis à celle de demain.
>
> Nous n'avons pas pris Mockito : nous vérifions le résultat, pas la liste des appels, et le même faux sert
> à tous les tests du service.

### 3:00 — Intégration et architecture

**[Clic]** flèche droite. **[Écran 4]** « Intégration et architecture : les deux autres niveaux »

> Deux autres niveaux complètent. Les tests d'intégration démarrent Spring et la base, et envoient de
> vraies requêtes. Ici : on déclare la Clio en panne, et le contrat d'Alice, le numéro 5, est annulé. Nous en
> avons peu, car ils sont lents : ils vérifient le trajet complet et les codes de réponse.
>
> Et le test d'architecture lit les imports. Si quelqu'un importe Spring dans le métier, il échoue et
> désigne la ligne. Au total, 39 tests, tous verts.

### 3:55 — Le bilan

**[Clic]** flèche droite. **[Écran 5]** « Ce que nous retenons, et ce qui reste à faire »

> Pour conclure. L'architecture place les règles au centre, sans dépendance au web ni à la base. Les
> patterns ont chacun résolu un problème précis. Et les tests vérifient le métier seul, sur n'importe
> quelle date.
>
> Il reste du travail : verrouiller un véhicule pendant une réservation, déclarer une réparation,
> authentifier les utilisateurs et garder les données. Ces deux derniers points se traitent dans les
> adapters, sans toucher aux règles.
>
> Merci de votre attention. Nous sommes prêts à répondre à vos questions.

**S'il reste du temps :** dans IntelliJ, clic droit sur `src/test/java`, puis « Run Tests ». Les 39 tests
passent en quelques secondes.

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
| Architecture | `ArchitectureTest` | 3 | Non | Le sens des dépendances |
| Intégration | `ApiIntegrationTest`, `LocationAutoApiApplicationTests` | 11 | Oui | Le trajet complet et les codes HTTP |

Les trois sortes de cas du cours (slide 71), dans `PeriodTest` :

| Cas | Test | Ce qu'il vérifie |
|---|---|---|
| Nominal | `overlapsWhenPeriodsShareSeveralDays` | Plusieurs jours en commun : chevauchement |
| Limite | `overlapsWhenPeriodsShareOnlyOneDay`, `doesNotOverlapWhenPeriodsFollowEachOther` | Le 27 et le 27 se chevauchent ; le 27 et le 28, non |
| Exception | `refusesAnEndBeforeTheStart` | Une fin avant le début lève `InvalidPeriodException` |

**À maîtriser :** slides 69 à 74 du cours ; `ContractServiceTest`, `InMemoryContractRepository`,
`ApiIntegrationTest`, `ArchitectureTest`.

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
6. Pour la partie 4, garder IntelliJ ouvert sur `src/test/java`.

**Afficher les prénoms :** dans `location-auto-front/js/config.js`, compléter la ligne `presenters`, dans
l'ordre des parties.

**Si l'API ne démarre pas :** continuer sur « Nos choix », qui fonctionne sans elle, et montrer les tests
dans IntelliJ.

**Si un lancement échoue :** ne pas s'acharner. Dire ce qui était attendu, et passer à la suite.

## Si l'on dépasse cinq minutes

| Partie | À couper en premier |
|---|---|
| 1 | Le paragraphe sur les microservices : il revient dans les questions |
| 2 | Le troisième lancement, la réservation valide |
| 3 | Les patterns écartés, à l'écran 5 : ils reviennent dans les questions |
| 4 | Le paragraphe sur Mockito |

On coupe du texte, jamais une démonstration, sauf en partie 2 où il y en a trois.
