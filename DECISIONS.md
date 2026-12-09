# Journal des décisions d'architecture — location-auto-api

Ce fichier trace **chaque choix important** du projet et **pourquoi** il a été fait.
Il est alimenté au fil de l'eau, dans l'ordre chronologique.

Le format s'inspire des *Architecture Decision Records* (ADR, Michael Nygard, 2011) :
pour chaque décision on note le **contexte**, la **décision**, la **justification**,
les **alternatives écartées** et les **conséquences** (y compris les inconvénients assumés).

Références utilisées :
- **[Cours]** *Architecture logicielle*, E. Waguet — slides citées par leur numéro.
- **[Sujet]** Sujet du TP — BFB de gestion des locations automobiles.
- **[Cockburn]** A. Cockburn, *Hexagonal Architecture (Ports & Adapters)*, 2005.
- **[Martin]** R. C. Martin, *Clean Architecture*, 2017 (Dependency Rule) et principes SOLID.
- **[Evans]** E. Evans, *Domain-Driven Design*, 2003.

| # | Décision | Statut |
|---|---|---|
| [ADR-001](#adr-001--architecture-hexagonale) | Architecture hexagonale | Acceptée |
| [ADR-002](#adr-002--un-domaine-indépendant-de-toute-technique) | Domaine indépendant de toute technique | Acceptée |
| [ADR-003](#adr-003--socle-technique--java-21-spring-boot-4-maven) | Socle : Java 21, Spring Boot 4, Maven | Acceptée |
| [ADR-004](#adr-004--choix-des-dépendances-et-de-leurs-scopes) | Choix des dépendances et de leurs scopes | Acceptée |
| [ADR-005](#adr-005--validation-sur-deux-niveaux) | Validation sur deux niveaux | Acceptée |
| [ADR-006](#adr-006--pas-de-lombok-pour-linstant) | Pas de Lombok pour l'instant | Acceptée |
| [ADR-007](#adr-007--maven-wrapper-fixé-en-3915) | Maven Wrapper fixé en 3.9.15 | Acceptée |
| [ADR-008](#adr-008--garantir-lisolation-du-domaine) | Garantir l'isolation du domaine | **À décider** |
| [ADR-009](#adr-009--structure-des-packages) | Structure des packages | Acceptée |
| [ADR-010](#adr-010--construire-de-lintérieur-vers-lextérieur) | Construire de l'intérieur vers l'extérieur | Acceptée |
| [ADR-011](#adr-011--pas-de-commentaires-dans-le-code-documentation-dans-explicationmd) | Pas de commentaires dans le code, documentation dans EXPLICATION.md | Acceptée |
| [ADR-012](#adr-012--un-port-in-par-cas-dutilisation) | Un Port IN par cas d'utilisation | Acceptée |
| [ADR-013](#adr-013--démarrage-automatique-des-contrats-par-planification) | Démarrage automatique des contrats par planification | Acceptée |
| [ADR-014](#adr-014--jeu-de-données-de-démonstration-chargé-par-datasql) | Jeu de données de démonstration chargé par `data.sql` | Acceptée |

---

## ADR-001 — Architecture hexagonale
*Date : 2026-12-01*

**Contexte.** Le sujet demande un soin particulier sur l'architecture, à présenter et justifier en
soutenance. Le métier annonce que les règles « sont encore toutes fraîches » et qu'il en manque
probablement : le cœur métier **va évoluer**. Le cours présente plusieurs architectures (REST,
événementielle, MCP, en couches, hexagonale).

**Décision.** Architecture hexagonale (Ports & Adapters), avec le vocabulaire du cours :
Domain, Ports IN / OUT, Adapters IN / OUT, Mappers, Application (Composition Root) — slides 39 à 47.

**Justification.**
- Le cours la présente comme « la suite logique du modèle en couche, mais avec un niveau de
  découplage plus élevé » (slide 40) : on garde la lisibilité des couches tout en isolant le métier.
- Nos règles métier sont **riches et liées au temps** (contrat en retard, annulation en cascade,
  annulation automatique sur panne). L'hexagonal permet de les tester **isolément** (slide 41)
  sans base de données ni serveur HTTP.
- On sait déjà qu'il y aura **plusieurs points d'entrée** : une API REST (actions des clients)
  et un traitement planifié (« le temps qui passe » : détecter les retards). En hexagonal, ce
  sont simplement deux Adapters IN qui appellent les mêmes Ports IN (slide 43).
- [Cockburn] : l'application doit pouvoir être pilotée aussi bien par un utilisateur, un test
  ou un batch, et développée isolément de sa base de données.

**Alternatives écartées.**
- *Architecture en couches classique* : plus simple, mais la couche métier y dépend
  généralement de la couche d'accès aux données (le métier connaît JPA). Moins de découplage.
- *Microservices* (un service par notion : clients / véhicules / contrats) : les règles
  métier croisent constamment les trois notions (un contrat lie un client et un véhicule, une
  panne annule des contrats). Les découper imposerait de la communication réseau et de la
  cohérence distribuée pour un gain nul à cette échelle. L'hexagonal n'empêche pas de découper
  plus tard : les frontières seront déjà nettes.

**Conséquences.** Plus de classes (ports, adapters, mappers) qu'un CRUD classique. Ce coût est
assumé : c'est le prix du découplage.

---

## ADR-002 — Un domaine indépendant de toute technique
*Date : 2026-12-01*

**Contexte.** Il faut décider si les objets métier (`Vehicle`, `Customer`, `Contract`) peuvent
porter des annotations de framework (`@Entity`, `@Component`, `@NotBlank`…).

**Décision.** Le package `domain` est en **Java pur** : aucun `import` de Spring, JPA, Jakarta
ou de toute autre bibliothèque technique.

**Justification.**
- [Cours] slide 41 : le Domain est « indépendant de la technique » et « testable isolément » ;
  slide 45 : les mappers évitent la « contamination des objets Domain » et gardent un domaine
  « indépendant des frameworks ».
- [Martin] *Dependency Rule* : les dépendances du code source ne pointent que vers l'intérieur ;
  les frameworks sont des détails.
- Argument concret : JPA **impose** un constructeur sans argument et pousse aux setters. Le
  domaine ne pourrait alors plus garantir ses invariants (ex. « un véhicule en panne ne peut
  pas être loué ») puisqu'on pourrait créer ou modifier un objet sans passer par les règles.
- Le modèle métier ne doit pas épouser la forme des tables (ex. une `Period` métier capable
  de détecter un chevauchement, là où la table n'a que deux colonnes de dates).

**Alternatives écartées.** Annoter directement le domaine avec JPA : plus rapide à écrire,
défendable sur un petit CRUD, mais contraire au cours et dangereux pour nos invariants.

**Conséquences.** Un modèle de persistance séparé (`VehicleEntity`…) et des mappers
(slide 45) : un peu de duplication, assumée.

---

## ADR-003 — Socle technique : Java 21, Spring Boot 4, Maven
*Date : 2026-12-01*

**Décision.** Java **21**, Spring Boot **4.2.0**, build **Maven** avec le **Maven Wrapper**,
packaging **jar**, configuration en `application.properties`. Group `org.imt`, package racine
`org.imt.locationautoapi`. Projet généré par Spring Initializr.

**Justification.**
- **Java 21** : version LTS (support long terme). Spring Boot 3+ exige au minimum Java 17
  (passage de `javax.*` à `jakarta.*`). La version du `pom.xml` doit correspondre au JDK utilisé.
- **Spring Boot 4.2.0** : version stable la plus récente, proposée par Initializr. Le projet
  était passé temporairement en 4.0.3 pendant la recherche de l'erreur d'import (voir ADR-007) ;
  une fois la vraie cause corrigée, on est revenu en 4.2.0. La branche la plus récente reçoit les
  correctifs de sécurité le plus longtemps, alors que la 4.0 arrive plus tôt en fin de support.
  Changer de version tient en une ligne grâce au parent (ADR-004) ; on vérifie ensuite avec
  `./mvnw test`.
- **Spring Initializr** : produit une base standard, reconnue par tout développeur Spring,
  avec des versions cohérentes entre elles.
- **Maven Wrapper** (`mvnw`) : tout le monde (développeur, CI, jury) construit avec la même
  version de Maven, sans avoir besoin de l'installer.
- **Jar** : Spring Boot embarque son serveur (Tomcat), pas besoin d'un serveur d'applications.
- **Properties** plutôt que YAML : configuration courte, pas de piège d'indentation.
- **Package racine** : `@SpringBootApplication` scanne son package et ses sous-packages ; tous
  les packages hexagonaux seront donc sous `org.imt.locationautoapi`. Le nom ne contient pas de
  tiret car `-` n'est pas autorisé dans un identifiant Java.

---

## ADR-004 — Choix des dépendances et de leurs scopes
*Date : 2026-12-01*

**Principe.** Chaque dépendance sert **un adapter ou l'Application, jamais le Domain**.

**Le parent `spring-boot-starter-parent`.** C'est la seule version écrite à la main. Il apporte
une **BOM** (*Bill Of Materials*) : une liste de versions testées ensemble pour des centaines de
bibliothèques. On évite ainsi d'avoir à accorder soi-même les versions (*dependency hell*).
Il configure aussi Maven (encodage, version Java, plugins).

**Les starters.** Un starter regroupe des bibliothèques **et** leur auto-configuration : Spring
détecte ce qui est présent et configure les composants correspondants. Spring Boot 4 a découpé
ses starters en modules plus fins (`starter-webmvc` remplace `starter-web`, un starter de test par
fonctionnalité, un module `h2console` séparé).

| Dépendance | Scope | Rôle | Place dans l'hexagone |
|---|---|---|---|
| `spring-boot-starter-webmvc` | compile | Spring MVC, Tomcat intégré, Jackson (JSON) | **Adapter IN** — API REST (slide 43) |
| `spring-boot-starter-data-jpa` | compile | Hibernate (ORM), Spring Data JPA, pool HikariCP | **Adapter OUT** — persistance (slide 44) |
| `h2` | **runtime** | Base SQL en mémoire | **Adapter OUT** — le « producteur » base de données |
| `spring-boot-h2console` | compile | Console web pour inspecter la base H2 | Outil de développement |
| `spring-boot-starter-validation` | compile | Hibernate Validator (`@NotBlank`, `@Past`, `@Valid`) | **Adapter IN** — validation des DTO (voir ADR-005) |
| `*-test` (webmvc, data-jpa, validation) | **test** | JUnit 5, AssertJ, Mockito, MockMvc, `@DataJpaTest` | Tests unitaires et d'intégration (slides 70 à 73) |

**Pourquoi ces scopes.**
- `runtime` pour H2 : le code ne peut pas importer de classe H2, il passe par JPA/JDBC.
  Remplacer H2 par PostgreSQL revient à changer une dépendance et une ligne de configuration,
  **sans toucher au code Java** — c'est exactement la promesse de la slide 44.
- `test` : ces bibliothèques ne sont visibles que dans `src/test` et ne sont pas embarquées dans
  le jar final.

**Pourquoi H2 pour commencer.** Zéro installation, base recréée à chaque démarrage : idéal pour
développer et tester. Le passage à une vraie base (PostgreSQL) sera une décision séparée.

**Le plugin `spring-boot-maven-plugin`.** Construit un jar exécutable (« fat jar » : code +
bibliothèques + Tomcat), lancé avec `java -jar` ou `./mvnw spring-boot:run`.

---

## ADR-005 — Validation sur deux niveaux
*Date : 2026-12-01*

**Contexte.** `spring-boot-starter-validation` permet d'annoter des classes avec `@NotBlank`,
`@Past`… On pourrait être tenté de les mettre sur les objets du domaine.

**Décision.** Deux niveaux distincts :
1. **Adapter IN** — validation **de format** sur les DTO reçus (champ obligatoire, date dans le
   passé…), avec Bean Validation. Une erreur donne un **400 Bad Request**.
2. **Domain** — **règles métier** en Java pur, dans les constructeurs et les méthodes
   (ex. « un véhicule en panne ne peut pas être loué », « deux contrats ne se chevauchent pas
   sur un même véhicule »).

**Justification.**
- Les annotations Bean Validation dans le domaine seraient une dépendance à un framework
  (contraire à l'ADR-002 et à la slide 41).
- Ces annotations **ne protègent rien par elles-mêmes** : elles ne sont vérifiées que si
  quelqu'un appelle le validateur. Un `new Vehicle(null, …)` passerait. Les règles du domaine,
  elles, s'appliquent **toujours**, quel que soit l'appelant (REST, batch, test).

---

## ADR-006 — Pas de Lombok pour l'instant
*Date : 2026-12-01*

**Décision.** Pas de Lombok au démarrage.

**Justification.** Raison **pédagogique** : écrire constructeurs et accesseurs à la main rend
visible tout le code, et donc explicable en soutenance. Ce n'est **pas** une contrainte de
l'hexagonal : Lombok n'agit qu'à la compilation (il génère du code puis disparaît), il ne crée
pas de dépendance à l'exécution.

**À noter.** Les `record` Java (depuis Java 16) couvrent déjà une bonne partie du besoin pour
les objets immuables (DTO, objets-valeurs), sans bibliothèque externe.

**Réversible.** On pourra l'ajouter plus tard si le code devient trop verbeux.

---

## ADR-007 — Maven Wrapper fixé en 3.9.15
*Date : 2026-12-01*

**Contexte.** À l'import du projet, IntelliJ IDEA 2025.3 échouait :
`Guice/MissingImplementation: No implementation for ArtifactHandlerManager was bound`, puis
`Dependency 'spring-boot-starter-data-jpa-test:4.0.3' not found` (le pom avait été passé en 4.0.3
pour tenter de contourner l'erreur, sans effet).

**Diagnostic.**
- En ligne de commande, `./mvnw test` réussissait : le projet et ses dépendances étaient
  corrects, l'artefact « introuvable » existe bien.
- IntelliJ était réglé sur « Use Maven wrapper », et le wrapper généré pointait vers
  **Maven 3.10.2**. Le moteur d'import Maven intégré à IntelliJ 2025.3 n'arrive pas à démarrer
  cette version (erreur d'injection de dépendances interne à Maven). Comme l'import plantait,
  IntelliJ ne téléchargeait rien et signalait l'artefact comme introuvable : la deuxième erreur
  n'était qu'une **conséquence** de la première.

**Décision.** Fixer `distributionUrl` du wrapper (`.mvn/wrapper/maven-wrapper.properties`) sur
**Maven 3.9.15**, la dernière version de la branche 3.9, compatible avec l'IDE.

**Justification.** On garde **une seule source de vérité** : l'IDE et la ligne de commande
utilisent la même version de Maven. L'alternative (régler IntelliJ sur son Maven intégré)
aurait réglé l'IDE, mais avec une version différente de celle de la ligne de commande.

**Réversible.** Quand IntelliJ supportera Maven 3.10, on pourra remonter la version.

---

## ADR-008 — Garantir l'isolation du domaine
*Statut : à décider*

**Problème.** Le projet est un seul module Maven : toutes les dépendances sont visibles par
toutes les classes. Rien n'empêche *techniquement* d'écrire `import org.springframework…`
dans le package `domain`. La règle de l'ADR-002 ne repose pour l'instant que sur la discipline.

**Options envisagées.**
- **Tests d'architecture avec ArchUnit** : un test unitaire échoue si une classe du domaine
  importe un package interdit. Simple, et reste un seul module.
- **Plusieurs modules Maven** (`domain`, `application`, `infrastructure`…) : le module
  `domain` n'a tout simplement aucune dépendance Spring dans son pom. Le compilateur garantit
  la règle, mais la structure du build est plus lourde.

---

## ADR-009 — Structure des packages
*Date : 2026-12-09*

**Contexte.** Il faut traduire les briques de l'hexagone (cours, slides 39 à 46) en packages Java,
sous le package racine `org.imt.locationautoapi` scanné par Spring (ADR-003).

**Décision.**

```
org.imt.locationautoapi
├── domain                      ← le cœur (slide 41) — Java pur
│   ├── model                   ← Customer, Vehicle, Contract, états, objets-valeurs
│   ├── exception               ← exceptions métier
│   ├── port
│   │   ├── in                  ← Ports IN : interfaces des cas d'utilisation (slide 42)
│   │   └── out                 ← Ports OUT : interfaces des besoins du domaine (slide 42)
│   └── service                 ← implémentations des Ports IN (orchestration métier)
├── adapter
│   ├── in
│   │   ├── rest                ← Adapter IN HTTP : contrôleurs (slide 43)
│   │   │   ├── dto             ← objets JSON de requête et de réponse
│   │   │   └── mapper          ← conversions DTO ↔ domaine (slide 45)
│   │   └── scheduler           ← Adapter IN « temps qui passe » : démarrages et retards
│   └── out
│       └── persistence         ← Adapter OUT : implémentations des Ports OUT (slide 44)
│           ├── entity          ← entités JPA
│           ├── repository      ← repositories Spring Data
│           └── mapper          ← conversions entité ↔ domaine (slide 45)
└── application                 ← Composition Root : assemblage Spring (slide 46)
```

Le rôle de chaque package et ce qu'il a le droit d'importer sont décrits dans `EXPLICATION.md`
(voir ADR-011).

**Justification.**
- **Les ports sont dans `domain`.** Sur le schéma de la slide 39, les « Interfaces » sont dessinées
  sur le bord du Domain. Les Ports OUT expriment les besoins du domaine (slide 42) : c'est donc le
  domaine qui les définit, avec son propre vocabulaire. C'est ce qui rend l'inversion de dépendance
  possible (slide 44).
- **Les implémentations des Ports IN sont dans `domain.service`** et non dans `application` :
  pour le cours, le Domain contient la « Logique Métier » (slide 39), et l'Application n'a **aucune**
  logique métier (slide 46).
- **`application` = Composition Root**, comme dans le cours (slide 46). Attention : dans d'autres
  références (Clean Architecture), « application » désigne la couche des cas d'utilisation. On suit
  ici le vocabulaire du cours.
- **Les adapters sont rangés par sens (`in` / `out`) puis par technologie (`rest`, `persistence`).**
  Ajouter un point d'entrée (ex. un batch qui détecte les contrats en retard) revient à ajouter
  `adapter.in.batch`, sans toucher au reste. C'est la promesse de la slide 43.
- **Les fichiers de toutes les classes prévues sont créés dès maintenant, avec un corps vide.**
  La structure complète est visible (dans l'IDE comme sur GitHub, qui ne versionne pas les dossiers
  vides), chaque fichier sera rempli à son étape. Le type de chaque fichier (classe, interface,
  enum) est déjà fixé : c'est un premier choix de conception.
- **Les adapters sont découpés en sous-packages par responsabilité** (`dto`, `mapper`, `entity`,
  `repository`) : un contrôleur, un DTO et un mapper ont des rôles différents, et le cours fait du
  Mapper une brique à part entière (slide 45).
- **Un `adapter.in.scheduler`** : les règles liées au « temps qui passe » (contrat en retard,
  annulation du contrat suivant) ne sont déclenchées par aucun utilisateur. C'est un second
  Adapter IN, qui appelle le même domaine que l'API REST.

**Alternatives écartées.**
- *Découpage par fonctionnalité d'abord* (`vehicle/`, `contract/`, `customer/`, chacun avec ses
  couches) : intéressant sur un gros projet, mais nos règles croisent constamment les trois notions
  (un contrat lie un client et un véhicule, une panne annule des contrats). Le découpage par brique
  hexagonale rend aussi l'architecture plus lisible pour la soutenance.
- *Ports dans un package séparé de `domain`* : brouille l'idée que les ports appartiennent au
  domaine.

**Conséquences.** La règle de dépendance se lit dans les noms de packages :
`adapter` → `domain` ← `application` ; `domain` ne dépend de rien. Elle ne repose pour l'instant que
sur la discipline (voir ADR-008, toujours à décider).

---

## ADR-010 — Construire de l'intérieur vers l'extérieur
*Date : 2026-12-09*

**Contexte.** Par quoi commencer : les adapters (contrôleurs, base de données) ou le domaine ?

**Décision.** On développe **du centre vers l'extérieur** :
1. le **modèle du domaine** et ses règles, avec leurs tests unitaires ;
2. les **Ports** (IN et OUT) et les **services** du domaine ;
3. les **Adapters** (REST, persistance) et l'assemblage dans **Application**.

**Justification.**
- Les dépendances pointent vers le domaine : les adapters ont besoin des ports, qui ont besoin du
  modèle. Commencer par les adapters, ce serait construire sur quelque chose qui n'existe pas encore.
- Le domaine est le cœur de valeur du projet (règles métier du sujet) et il est testable sans Spring
  (slide 41) : on valide les règles métier en premier, vite et à moindre coût.
- On évite le piège classique où la forme de la base de données ou du JSON dicte le modèle métier.

**Alternatives écartées.** Commencer par l'API REST et la base (approche « CRUD d'abord ») : on voit
un résultat plus tôt, mais le modèle risque d'épouser les tables et les règles finissent dispersées
dans les contrôleurs.

**Conséquences.** Pendant les premières étapes, l'application ne fera rien de visible : tout se
vérifie par des tests unitaires.

---

## ADR-011 — Pas de commentaires dans le code, documentation dans EXPLICATION.md
*Date : 2026-12-09*

**Contexte.** Il faut décider où vit l'explication de l'architecture : dans le code (Javadoc,
commentaires) ou dans un document à part.

**Décision.** Le code source ne contient **pas de commentaires**. L'architecture est expliquée dans
`EXPLICATION.md` (destiné à l'équipe) et les choix sont justifiés dans `DECISIONS.md`.

**Justification.**
- Un seul endroit de référence : l'explication ne se retrouve pas dupliquée entre des dizaines de
  fichiers, avec le risque que les copies divergent.
- Le code doit se comprendre par lui-même : des noms explicites (`DeclareVehicleBrokenDownUseCase`,
  `VehicleUnavailableException`) et une structure de packages lisible valent mieux qu'un commentaire, qui
  vieillit sans que le compilateur ne le vérifie (R. C. Martin, *Clean Code*, chapitre 4).
- Un document Markdown se lit facilement sur GitHub, sans ouvrir l'IDE.

**Alternatives écartées.** Javadoc dans chaque `package-info.java` : la documentation est au plus
près du code, mais elle est dispersée et moins lisible pour quelqu'un qui découvre le projet.

**Conséquences.** `EXPLICATION.md` doit être tenu à jour à chaque évolution de la structure. Un nom
de classe ou de méthode peu clair se corrige en le renommant, pas en le commentant.

---

## ADR-012 — Un Port IN par cas d'utilisation
*Date : 2026-12-09*

**Contexte.** Les Ports IN décrivent ce que l'application sait faire (slide 42). On peut les
regrouper par notion (une interface `ContractUseCase` avec toutes les opérations) ou les découper
(une interface par action).

**Décision.**
- **Une interface par cas d'utilisation** dans `domain.port.in`, nommée `VerbeNotionUseCase`
  (`CreateContractUseCase`, `CancelContractUseCase`, `CheckLateContractsUseCase`…), y compris pour
  les lectures (`FindCustomerUseCase`).
- **Une implémentation par notion** dans `domain.service` : `ContractService` implémente tous les cas
  d'utilisation des contrats.
- Les Adapters IN passent **toujours** par un Port IN, même pour une simple lecture : ils n'appellent
  jamais un Port OUT ni un repository.

**Justification.**
- *Principe de ségrégation des interfaces* (le « I » de SOLID, [Martin]) : chaque appelant ne dépend
  que de ce qu'il utilise. `ContractScheduler` ne voit que `StartDueContractsUseCase` et
  `CheckLateContractsUseCase`.
- La liste des fichiers de `domain.port.in` se lit comme la liste des fonctionnalités de
  l'application.
- Un seul chemin pour toutes les demandes (Adapter IN → Port IN → domaine → Port OUT → Adapter OUT) :
  une règle ajoutée plus tard sur une lecture (droits, contrat affiché en retard…) se place dans le
  service sans toucher aux contrôleurs.
- Un cas d'utilisation n'est pas une opération de stockage : `FindCustomerUseCase` transforme
  l'absence de résultat en erreur métier (`CustomerNotFoundException`) ; `ReturnVehicleUseCase`
  modifie un contrat **et** un véhicule.

**Alternatives écartées.**
- *Une interface par notion* (`CustomerUseCase`…) : moins de fichiers, mais chaque appelant dépend de
  toutes les opérations.
- *Contrôleur → repository directement pour les lectures* : plus court, mais l'Adapter IN dépendrait
  d'un Port OUT et contournerait le domaine.

**Conséquences.** Plus de fichiers, et des services qui, pour les lectures simples, ne font presque
que transmettre l'appel au Port OUT. Coût assumé pour la cohérence.

---

## ADR-013 — Démarrage automatique des contrats par planification
*Date : 2026-12-09*

**Contexte.** Un contrat est créé « en attente » (`PENDING`). Le sujet ne dit pas qui le fait passer
« en cours » (`IN_PROGRESS`) ni qui met le véhicule « en location » (`RENTED`). C'est une règle
manquante, que le sujet nous invite à proposer.

**Décision.**
- Un cas d'utilisation `StartDueContractsUseCase` démarre tous les contrats en attente dont la date de
  début est arrivée : le contrat passe `IN_PROGRESS`, le véhicule passe `RENTED`.
- Il est déclenché **automatiquement** par `ContractScheduler` (`adapter.in.scheduler`), qui déclenche
  aussi la détection des retards (`CheckLateContractsUseCase`).

**Justification.**
- Dans une vraie agence, ce serait au vendeur de démarrer le contrat (bouton « remise des clés »).
  Ici, l'objectif est de démontrer l'architecture : une planification suffit et évite de construire
  un écran de back-office.
- **L'hexagone rend ce choix réversible à moindre coût.** Le démarrage est un cas d'utilisation du
  domaine ; le scheduler n'en est qu'un déclencheur. Ajouter plus tard le bouton du vendeur
  reviendrait à ajouter un endpoint REST (un autre Adapter IN) qui appelle un cas d'utilisation de
  démarrage, sans toucher aux règles.
- C'est aussi au démarrage que s'applique une règle du sujet : si le contrat précédent sur le même
  véhicule est en retard et bloque le démarrage, le contrat suivant est annulé. Regrouper démarrage et
  retards dans le même scheduler garde ces traitements liés au temps au même endroit.

**Alternatives écartées.** `StartContractUseCase` déclenché par le vendeur via l'API : plus réaliste,
mais hors du périmètre de la démonstration.

**Conséquences.** Le véhicule ne passe « en location » qu'au passage du scheduler : entre la date de
début et ce passage, il apparaît encore « disponible ». La fréquence du scheduler fixe ce délai.

---

## ADR-014 — Jeu de données de démonstration chargé par `data.sql`
*Date : 2026-12-09*

**Contexte.** On veut, dès le démarrage, des clients, des véhicules et des contrats dans tous leurs
états, pour pouvoir manipuler l'API sans tout saisir à la main.

**Décision.**
- Un script `src/main/resources/data.sql`, exécuté par Spring Boot au démarrage, insère le jeu de
  données décrit dans `EXPLICATION.md`.
- Les dates sont **relatives au jour du lancement** (« il y a 3 jours », « dans 5 jours ») : le jeu de
  données reste cohérent quel que soit le jour où l'on lance l'application.
- Il sera écrit quand les entités JPA existeront, puisqu'il dépend des tables.

**Justification.**
- Le jeu de données est une affaire de **persistance** : il remplit des tables, il relève donc de
  l'Adapter OUT, pas du domaine.
- Par défaut, Spring Boot n'exécute ces scripts **que pour une base embarquée** comme H2
  (`spring.sql.init.mode=embedded`) : le jour où l'on branche PostgreSQL, ces données de test ne
  risquent pas d'atterrir dans une vraie base.
- On peut placer directement des contrats dans n'importe quel état (`COMPLETED`, `LATE`,
  `CANCELLED`…), ce qui est indispensable pour une démonstration.

**Alternatives écartées.** Un chargeur Java (`CommandLineRunner`) qui passerait par les Ports IN : les
données traverseraient les règles métier, ce qui est plus « pur ». Mais les règles empêcheraient de
créer directement un contrat déjà terminé ou en retard sans simuler le passage du temps. Le gain ne
vaut pas la complexité pour des données de démonstration.

**Conséquences.**
- Ces données **contournent les règles métier** : elles doivent être écrites à la main de façon
  cohérente (pas deux contrats actifs qui se chevauchent sur un même véhicule, un véhicule en
  location a bien un contrat en cours…).
- Hibernate crée les tables au démarrage ; il faudra indiquer à Spring d'exécuter `data.sql`
  **après** cette création (`spring.jpa.defer-datasource-initialization=true`).
