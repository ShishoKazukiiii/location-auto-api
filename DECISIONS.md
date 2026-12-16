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
- **[GoF]** E. Gamma, R. Helm, R. Johnson, J. Vlissides, *Design Patterns*, 1994.

| # | Décision | Statut |
|---|---|---|
| [ADR-001](#adr-001--architecture-hexagonale) | Architecture hexagonale | Acceptée |
| [ADR-002](#adr-002--un-domaine-indépendant-de-toute-technique) | Domaine indépendant de toute technique | Acceptée |
| [ADR-003](#adr-003--socle-technique--java-21-spring-boot-4-maven) | Socle : Java 21, Spring Boot 4, Maven | Acceptée |
| [ADR-004](#adr-004--choix-des-dépendances-et-de-leurs-scopes) | Choix des dépendances et de leurs scopes | Acceptée |
| [ADR-005](#adr-005--validation-sur-deux-niveaux) | Validation sur deux niveaux | Acceptée |
| [ADR-006](#adr-006--pas-de-lombok-pour-linstant) | Pas de Lombok pour l'instant | Acceptée |
| [ADR-007](#adr-007--maven-wrapper-fixé-en-3915) | Maven Wrapper fixé en 3.9.15 | Acceptée |
| [ADR-008](#adr-008--garantir-lisolation-du-domaine) | Isolation du domaine vérifiée par un test | Acceptée |
| [ADR-009](#adr-009--structure-des-packages) | Structure des packages | Acceptée |
| [ADR-010](#adr-010--construire-de-lintérieur-vers-lextérieur) | Construire de l'intérieur vers l'extérieur | Acceptée |
| [ADR-011](#adr-011--pas-de-commentaires-dans-le-code-documentation-dans-explicationmd) | Pas de commentaires dans le code, documentation dans EXPLICATION.md | Acceptée |
| [ADR-012](#adr-012--un-port-in-par-cas-dutilisation) | Un Port IN par cas d'utilisation | Acceptée |
| [ADR-013](#adr-013--démarrage-automatique-des-contrats-par-planification) | Démarrage automatique des contrats par planification | Acceptée |
| [ADR-014](#adr-014--jeu-de-données-de-démonstration-chargé-par-datasql) | Jeu de données de démonstration chargé par `data.sql` | Acceptée |
| [ADR-015](#adr-015--front-dadministration-séparé-sans-framework) | Front d'administration séparé, sans framework | Acceptée |
| [ADR-016](#adr-016--forme-des-endpoints-rest) | Forme des endpoints REST | Acceptée, routes d'action remplacées par ADR-025 |
| [ADR-017](#adr-017--un-front-pensé-pour-la-soutenance) | Un front pensé pour la soutenance | Acceptée, organisation modifiée par ADR-021 |
| [ADR-018](#adr-018--endpoints-de-démonstration-et-horloge-injectée) | Endpoints de démonstration et horloge injectée | Acceptée |
| [ADR-019](#adr-019--la-transaction-est-ouverte-par-les-adapters-in) | La transaction est ouverte par les Adapters IN | Acceptée |
| [ADR-020](#adr-020--précisions-apportées-aux-règles-du-sujet) | Précisions apportées aux règles du sujet | Acceptée |
| [ADR-021](#adr-021--le-front-en-trois-espaces--nos-choix-démo-guidée-manipulation-libre) | Le front en trois espaces : nos choix, démo guidée, manipulation libre | Acceptée |
| [ADR-022](#adr-022--les-logs-sont-dans-les-adapters) | Les logs sont dans les adapters | Acceptée |
| [ADR-023](#adr-023--les-design-patterns-retenus-et-ceux-écartés) | Les design patterns retenus, et ceux écartés | Acceptée |
| [ADR-024](#adr-024--stratégie-de-test--un-métier-testé-seul-avec-des-faux-écrits-à-la-main) | Stratégie de test : un métier testé seul, avec des faux écrits à la main | Acceptée |
| [ADR-025](#adr-025--une-api-restful--les-cinq-règles-du-cours) | Une API RESTful : les cinq règles du cours | Acceptée |
| [ADR-026](#adr-026--un-événement-pour-prévenir-le-client-dune-annulation) | Un événement pour prévenir le client d'une annulation | Acceptée, étendue par ADR-027 |
| [ADR-027](#adr-027--deux-événements-de-plus--réservation-confirmée-et-retard) | Deux événements de plus : réservation confirmée et retard | Acceptée |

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
fonctionnalité).

| Dépendance | Scope | Rôle | Place dans l'hexagone |
|---|---|---|---|
| `spring-boot-starter-webmvc` | compile | Spring MVC, Tomcat intégré, Jackson (JSON) | **Adapter IN** — API REST (slide 43) |
| `spring-boot-starter-data-jpa` | compile | Hibernate (ORM), Spring Data JPA, pool HikariCP | **Adapter OUT** — persistance (slide 44) |
| `h2` | **runtime** | Base SQL en mémoire | **Adapter OUT** — le « producteur » base de données |
| `spring-boot-starter-validation` | compile | Hibernate Validator (`@NotBlank`, `@Past`, `@Valid`) | **Adapter IN** — validation des DTO (voir ADR-005) |
| `spring-boot-starter-webmvc-test` | **test** | JUnit 5, AssertJ, Mockito, MockMvc | Tests unitaires et d'intégration (slides 70 à 73) |

**Pourquoi ces scopes.**
- `runtime` pour H2 : le code ne peut pas importer de classe H2, il passe par JPA/JDBC.
  Remplacer H2 par PostgreSQL revient à changer une dépendance et une ligne de configuration,
  **sans toucher au code Java** — c'est exactement la promesse de la slide 44.
- `test` : ces bibliothèques ne sont visibles que dans `src/test` et ne sont pas embarquées dans
  le jar final.

**Pourquoi H2 pour commencer.** Zéro installation, base recréée à chaque démarrage : idéal pour
développer et tester. Le passage à une vraie base (PostgreSQL) sera une décision séparée.

**Révision (2026-12-11).** La console H2 et les starters de test JPA et validation, ajoutés au départ,
n'étaient pas utilisés : ils ont été retirés.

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
*Date : 2026-12-11*

**Problème.** Le projet est un seul module Maven : toutes les dépendances sont visibles par
toutes les classes. Rien n'empêche *techniquement* d'écrire `import org.springframework…`
dans le package `domain`. La règle de l'ADR-002 ne reposait que sur la discipline.

**Décision.** Un test JUnit, `ArchitectureTest`, lit les fichiers source et échoue si :
- une classe de `domain` importe autre chose que `domain` ou `java.*` ;
- un Adapter IN référence un Adapter OUT, un Port OUT ou un service du domaine ;
- un Adapter OUT référence un Adapter IN, un Port IN ou un service du domaine.

**Justification.** La règle la plus importante du projet est vérifiée à chaque `./mvnw test`, sans
dépendance supplémentaire, et le test se lit en une minute.

**Alternatives écartées.**
- *ArchUnit* : bibliothèque spécialisée, qui analyse le code compilé et permet des règles plus fines.
  C'est l'étape suivante si nos règles se compliquent ; trois règles simples n'en ont pas besoin.
- *Plusieurs modules Maven* : le module `domain` n'aurait aucune dépendance Spring et le compilateur
  garantirait la règle. C'est la garantie la plus forte, mais le build est plus lourd.

**Conséquences.** Le contrôle porte sur le texte des fichiers : il est plus simple, et moins complet,
qu'une analyse du code compilé.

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

Un package `demo`, hors de l'hexagone, s'est ajouté ensuite pour les outils de soutenance (ADR-018).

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
`adapter` → `domain` ← `application` ; `domain` ne dépend de rien. Un test la vérifie (ADR-008).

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
début et ce passage, il apparaît encore « disponible ». La fréquence du scheduler fixe ce délai. En
particulier, un contrat créé pour le jour même après le passage de la nuit ne démarre qu'au passage
suivant : limite connue, que lèverait un démarrage par le vendeur.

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
- Il dépend des tables, donc des entités JPA : les deux évoluent ensemble.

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
- Hibernate crée les tables au démarrage ; on indique donc à Spring d'exécuter `data.sql`
  **après** cette création (`spring.jpa.defer-datasource-initialization=true`).

---

## ADR-015 — Front d'administration séparé, sans framework
*Date : 2026-12-10*

**Contexte.** On veut un écran pour manipuler l'API pendant le développement et la soutenance : voir
les clients, les véhicules et les contrats, en créer, annuler un contrat, déclarer une panne. Il
s'adresse à un administrateur de l'agence, pas aux clients.

**Décision.**
- Le front est un projet à part, `location-auto-front/`, à côté de `location-auto-api/` (dans le
  dossier parent `projet_architecture/`).
- Il est écrit en **HTML, CSS et JavaScript sans framework ni outil de build** : une page, un fichier
  de configuration, un fichier d'appels à l'API, un fichier d'écran.
- Il ne parle à l'API qu'en **HTTP/JSON**. Il ne contient **aucune règle métier** : il affiche les
  refus de l'API (409, 404…) tels quels.

**Justification.**
- **Le front est hors de l'hexagone.** Pour l'API, c'est un client HTTP comme un autre (Postman, une
  autre application). C'est le contrôleur REST qui est l'Adapter IN, pas le front. Le séparer
  physiquement rend cette frontière visible : rien dans le front ne peut importer une classe Java.
- **Aucune règle dans le front** : si le front vérifiait lui-même « véhicule en panne », la règle
  existerait en deux endroits, et un autre client (Postman) la contournerait. Le domaine reste la
  seule source de vérité.
- **Sans framework** : le sujet porte sur l'architecture de l'API. Un framework (Angular, React)
  ajouterait Node, un build et beaucoup de concepts sans rien apporter à la démonstration. On peut
  migrer plus tard sans toucher à l'API, puisque le contrat HTTP ne change pas.

**Alternatives écartées.**
- Servir les pages depuis l'API (`src/main/resources/static`) : plus simple à lancer (pas de CORS),
  mais mélange le client et le serveur dans le même projet et brouille la frontière de l'hexagone.
- Un framework front (Angular, React, Vue) : surdimensionné pour un écran d'administration.

**Conséquences.**
- Le front et l'API tournent sur deux origines différentes (`localhost:5500` et `localhost:8081`).
  Le navigateur bloque ces appels par défaut : l'API **autorise l'origine du front (CORS)**, dans
  `CorsConfiguration` (Adapter IN REST). Tous les ports de `localhost` sont acceptés, car le front peut
  être servi par Python (5500) ou par IntelliJ (63342). Les autres origines sont refusées.
- Le front suppose une forme d'API (URL, noms des champs JSON) : voir ADR-016. Les deux doivent
  rester alignés.
- Le front n'est pas dans le dépôt Git de l'API : il lui faudra son propre dépôt, ou un dépôt commun.

---

## ADR-016 — Forme des endpoints REST
*Date : 2026-12-10*

**Contexte.** Le front (ADR-015) a besoin de connaître les URL et le JSON de l'API avant que les
contrôleurs soient codés. Le cours fixe les conventions REST : l'URI identifie une ressource, le
verbe HTTP identifie l'opération ([Cours] slides 11 à 13).

**Décision.**

| Verbe et URL | Port IN appelé |
|---|---|
| `GET /api/v1/customers` | `FindCustomerUseCase` |
| `POST /api/v1/customers` | `CreateCustomerUseCase` |
| `GET /api/v1/vehicles` | `FindVehicleUseCase` |
| `POST /api/v1/vehicles` | `CreateVehicleUseCase` |
| `POST /api/v1/vehicles/{registrationNumber}/breakdown` | `DeclareVehicleBrokenDownUseCase` |
| `GET /api/v1/contracts` | `FindContractUseCase` |
| `POST /api/v1/contracts` | `CreateContractUseCase` |
| `POST /api/v1/contracts/{id}/cancel` | `CancelContractUseCase` |
| `POST /api/v1/contracts/{id}/return` | `ReturnVehicleUseCase` |

- Un véhicule est identifié par son **immatriculation** (unique selon le sujet) ; un client et un
  contrat par un **identifiant numérique** généré.
- Champs JSON : `lastName`, `firstName`, `birthDate`, `driverLicenseNumber`, `address` (client) ;
  `registrationNumber`, `brand`, `model`, `engine`, `color`, `acquisitionDate`, `state` (véhicule) ;
  `id`, `customerId`, `registrationNumber`, `startDate`, `endDate`, `state` (contrat). Dates au
  format ISO `AAAA-MM-JJ`.
- Les erreurs sont renvoyées au format standard *Problem Details* (RFC 9457 : `title`, `status`,
  `detail`), que Spring sait produire.

**Justification.**
- Les créations et lectures suivent directement le cours : `POST` pour créer, `GET` pour lire, une
  ressource au pluriel par notion ([Cours] slides 12 et 13).
- **Les changements d'état sont des actions métier, pas des modifications de champ.** On aurait pu
  écrire `PATCH /contracts/{id}` avec `{"state": "CANCELLED"}`. Mais le client pourrait alors demander
  n'importe quelle transition (`COMPLETED` → `PENDING`), et déclarer une panne a des effets en cascade
  (annulation des contrats en attente). Chaque action correspond donc à **un Port IN**, avec une URL
  qui la nomme. C'est un écart assumé au « tout par les verbes HTTP » : la règle 2 du cours reste
  respectée pour les créations et lectures.
- Une URL par Port IN garde le contrôleur fin : il traduit, il ne décide pas (ADR-012).

**Alternatives écartées.**
- `PATCH` sur le champ `state` : plus « pur » en REST, mais il déporte vers le client la connaissance
  des transitions autorisées.
- `PUT` avec le contrat complet : même problème, et oblige à renvoyer tous les champs.

**Conséquences.**
- **Confirmé le 2026-12-11** : les contrôleurs respectent ce contrat. Chaque ressource se lit aussi
  seule (`GET /customers/{id}`, `/vehicles/{registrationNumber}`, `/contracts/{id}`).
- Une fin avant le début, ou un début dans le passé, renvoie **400** : la règle est dans le domaine,
  mais la demande est incorrecte en elle-même, quel que soit l'état des données. **409** est réservé aux refus
  qui dépendent de l'existant (véhicule en panne, déjà loué, doublon).
- Un refus du domaine porte un champ `code`, avec le nom de l'exception (`VehicleUnavailableException`,
  `InvalidPeriodException`…). Un refus de format n'en a pas : l'appelant sait donc qui a refusé.
- Une immatriculation est acceptée en minuscules ou en majuscules : l'Adapter IN la normalise partout de
  la même façon (`RegistrationNumberFormat`).
- Les textes sont limités à 255 caractères, la taille des colonnes : au-delà, l'API répond 400.
- L'API écoute sur le port **8081** : 8080 est souvent déjà pris par d'autres logiciels.
- **Bilan (2026-12-14)** : l'API respecte les règles 1 à 3 du cours (slide 11), avec l'écart assumé des
  actions. Elle ne respecte pas la règle 4 (des liens entre ressources) ni la règle 5 (un jeton
  d'authentification). Elle est donc au **niveau 2** du modèle de maturité de Richardson (slide 15). Pas
  de `PUT` ni de `DELETE` : le sujet ne demande ni modification ni suppression.
- **Révision (2026-12-15)** : les routes d'action sont remplacées par `PATCH` sur la ressource, et l'API
  ajoute des liens et un jeton. Elle respecte désormais les cinq règles : voir ADR-025.

---

## ADR-017 — Un front pensé pour la soutenance
*Date : 2026-12-10*

**Contexte.** Le front servira surtout à la **soutenance** : il doit montrer, devant un jury, que les
règles du sujet sont appliquées et **où** elles le sont dans l'architecture. Un simple écran CRUD
montre des données, pas l'architecture.

**Décision.** Le front d'ADR-015 devient un outil de démonstration :
- **Voyage dans l'hexagone** : pour chaque action, un schéma anime le parcours de la requête
  (Extérieur → Adapter IN → Port IN → Domaine → Port OUT → Adapter OUT → Base), avec le nom de nos
  classes. L'arrêt est déduit du code HTTP, selon la validation à deux niveaux (ADR-005) :
  - `400` s'arrête dans l'Adapter IN, sauf s'il vient d'une règle de `Period` (ADR-016) ;
  - `404` et `409` s'arrêtent dans le domaine ;
  - `2xx` traverse tout l'hexagone.
- **Journal HTTP** : chaque échange (verbe, URL, code, durée, corps de requête et de réponse) est
  listé et peut être rejoué sur le schéma.
- **Scénarios** : une carte par règle du sujet (et par règle proposée), qui envoie les vraies requêtes
  et vérifie la réponse attendue. Un bouton « Démo complète » les enchaîne.
- **Tableau de bord** : indicateurs, planning des locations par véhicule, liste « À surveiller ».
- **Mode projecteur** : agrandit les textes pour le vidéoprojecteur.
- **Tout passe par la vraie API.** Si elle ne répond pas, une bannière rouge l'indique, rien n'est
  affiché, et chaque scénario est marqué « Non vérifié ».

**Justification.**
- Le schéma animé **rend visible** ce qu'on doit justifier à l'oral : où vit chaque règle, et
  pourquoi un format invalide ne dérange jamais le domaine.
- Les scénarios transforment les règles du sujet en **démonstrations reproductibles**, sans saisie à la
  main devant le jury.
- Un scénario « Conforme » veut donc toujours dire que l'API Java a appliqué la règle.

**Alternatives écartées.**
- Une API simulée dans le front, pour répéter sans démarrer l'API. Elle a existé au début du projet, puis
  a été supprimée le 2026-12-11 : elle recopiait les règles de location en JavaScript, et un scénario
  simulé pouvait passer pour une preuve.
- Afficher les vrais logs du serveur : il faudrait un canal serveur → navigateur (événements,
  WebSocket). C'est plus fidèle, mais à envisager seulement quand l'API existera.

**Conséquences.**
- Le front ne sert à rien sans l'API : il faut la démarrer avant de répéter. Seuls « Nos choix » et « Pour
  le groupe » restent lisibles sans elle.
- Le parcours affiché est **déduit** de la réponse (code HTTP et champ `code`, voir ADR-016) et de la
  table URL → Port IN, pas observé dans le serveur. Il faut le présenter comme tel.
- Les scénarios cherchent leurs données par contenu (un véhicule en panne, un contrat en cours…) et
  non par identifiant : ils fonctionnent avec le jeu de données d'ADR-014 tant qu'il garde ces cas.

- **Identité visuelle (2026-12-10)** : le vocabulaire visuel de la route. Les immatriculations
  s'affichent comme des plaques, et la typographie Barlow est dessinée d'après la signalisation
  routière. L'hexagone animé reste le seul élément fort. Les polices viennent de Google Fonts : sans
  réseau le jour de la soutenance, le navigateur prend une police système et l'écran reste
  utilisable. Pour être sûr de l'avoir, il faudra copier les polices dans le projet.

---

## ADR-018 — Endpoints de démonstration et horloge injectée
*Date : 2026-12-10*

**Contexte.** Deux règles dépendent du **temps qui passe** : le démarrage automatique (ADR-013) et le
retard qui annule le contrat suivant. Devant un jury, on ne peut pas attendre un jour, ni attendre le
passage du scheduler.

**Décision.**
- Le domaine ne lit jamais la date système directement (`LocalDate.now()`). Il reçoit une
  **horloge** (`java.time.Clock`, classe du JDK) par son constructeur, comme il reçoit ses Ports OUT.
- Des endpoints **réservés à la démonstration**, dans un `DemoController` actif seulement avec un
  profil Spring `demo` :

| Verbe et URL | Effet |
|---|---|
| `POST /api/v1/demo/scheduler/run` | Appelle tout de suite `CheckLateContractsUseCase` puis `StartDueContractsUseCase`, comme `ContractScheduler` |
| `GET /api/v1/demo/clock` | Renvoie la date courante de l'application |
| `POST /api/v1/demo/clock/advance` | Avance l'horloge de `days` jours |
| `POST /api/v1/demo/reset` | Recharge le jeu de données de démonstration |

*Révision (2026-12-16)* : ces routes sont devenues `POST /demo/scheduler-runs`, `GET` et
`PATCH /demo/clock` (avec `{"daysAhead": n}`, une avance absolue) et `POST /demo/resets`, pour respecter
les règles REST (ADR-025). Leur rôle ne change pas.

**Justification.**
- **Le temps est une dépendance extérieure**, comme la base de données. Un domaine qui appelle
  `LocalDate.now()` est impossible à tester sur « demain ». Avec une horloge injectée, un test unitaire
  fixe la date qu'il veut, et la démonstration aussi.
- `java.time.Clock` est dans le JDK : le domaine reste en Java pur (ADR-002).
- `scheduler/run` illustre l'intérêt des Ports IN : **deux Adapters IN** (le scheduler et un endpoint)
  appellent **le même cas d'utilisation**, sans dupliquer la règle (ADR-013).
- Le profil `demo` garantit que ces endpoints n'existent pas en dehors de la démonstration.

**Alternatives écartées.**
- Modifier les dates en base pour simuler le temps : on toucherait aux données au lieu de l'horloge,
  et les tests resteraient dépendants du jour réel.
- Un Port OUT `ClockPort` maison : plus « pur », mais `java.time.Clock` joue déjà ce rôle d'abstraction
  sans dépendre d'aucun framework.

**Conséquences.**
- `clock/advance` et `reset` agissent **sans passer par le domaine** : ce sont des outils techniques de
  démonstration, pas des cas d'utilisation. Le front l'affiche ainsi (étapes grisées).
- L'horloge de démonstration doit être partagée par le domaine et le scheduler, pour qu'ils voient la
  même date.

**Confirmé en codant (2026-12-11).**
- Ces classes sont dans un package `demo` à part, hors de `adapter` : on voit d'un coup d'œil ce qui
  n'appartient pas à l'application.
- `DomainConfiguration` fournit l'horloge du système, sauf avec le profil `demo`, où `DemoClock` la
  remplace. Le domaine ne voit aucune différence : il reçoit un `Clock`.
- Le profil `demo` est actif **par défaut** (`spring.profiles.default=demo`), pour démarrer sans
  réglage. Un déploiement réel devrait choisir un autre profil.

---

## ADR-019 — La transaction est ouverte par les Adapters IN
*Date : 2026-12-11*

**Contexte.** Déclarer une panne modifie un véhicule **et** annule plusieurs contrats. Si une écriture
échoue au milieu, tout doit être annulé. Spring le fait avec `@Transactional`, mais cette annotation
est interdite dans le domaine (ADR-002).

**Décision.** `@Transactional` est posée sur les contrôleurs, sur `ContractScheduler` et sur la méthode
du `DemoController` qui lance le scheduler.

**Justification.**
- Un appel d'Adapter IN correspond à un cas d'utilisation : c'est la bonne taille pour « tout ou rien ».
- Le domaine reste en Java pur.
- Une exception métier est une `RuntimeException` : Spring annule alors la transaction tout seul.

**Alternatives écartées.**
- *Sur les Adapters OUT* : chaque `save` aurait sa propre transaction. Une panne pourrait être
  enregistrée sans que ses contrats soient annulés.
- *Sur les services du domaine* : le plus courant dans un projet Spring en couches, mais le domaine
  dépendrait de Spring.
- *Un décorateur transactionnel autour de chaque Port IN, dans `application`* : plus pur, mais une
  classe de plus par port.

**Conséquences.**
- Un nouvel Adapter IN doit penser à ouvrir sa transaction.
- Deux réservations envoyées **exactement en même temps** pourraient encore passer toutes les deux la
  vérification de chevauchement. Il faudrait un verrou sur le véhicule : non traité ici.

---

## ADR-020 — Précisions apportées aux règles du sujet
*Date : 2026-12-11*

**Contexte.** Le sujet laisse des cas ouverts. Il a fallu trancher en codant le domaine.

**Décision.**

| Cas | Choix |
|---|---|
| Deux contrats qui se touchent (fin le 27, début le 27) | Ils se **chevauchent** : les jours de début et de fin sont inclus |
| Location qui commence dans le passé | **Refusée**. Elle peut commencer aujourd'hui |
| Contrat qui se termine aujourd'hui | Pas encore en retard : il le devient le **lendemain** |
| Véhicule non rendu après la date de fin | Il reste occupé **jusqu'à aujourd'hui** inclus : on ne peut pas le louer aujourd'hui, mais on peut le réserver pour plus tard |
| Annulation par l'utilisateur | Seulement un contrat **en attente** ; un contrat en cours se termine par un retour |
| Panne pendant une location | Les contrats en attente sont annulés ; le contrat en cours continue, et le véhicule rendu **reste en panne** |
| Retard qui bloque le suivant | Le contrat suivant est annulé **le jour où il devait démarrer**, pas avant : le véhicule peut encore être rendu à temps |
| Nom et prénom d'un client | Comparés **sans tenir compte des majuscules** |

**Autres choix de conception.**
- `Contract` garde l'**identifiant** du client et l'immatriculation du véhicule, pas les objets entiers.
  On ne charge que le nécessaire, et l'état d'un véhicule n'existe qu'à un seul endroit.
- Les transitions d'état sont des méthodes (`start`, `cancel`, `markLate`, `complete`) qui refusent une
  transition interdite (`InvalidStateTransitionException`). Il n'y a pas de `setState`.

**Alternatives écartées.** Annuler le contrat suivant dès que le retard est constaté : on annulerait
des réservations lointaines pour un jour de retard.

**Conséquences.** Réparer un véhicule en panne n'est pas prévu : le sujet n'en parle pas.

---

## ADR-021 — Le front en trois espaces : nos choix, démo guidée, manipulation libre
*Date : 2026-12-11*

**Contexte.** Les scénarios préparés et les écrans de gestion étaient des onglets côte à côte : on ne
voyait pas ce qui était préparé et ce qui était fait en direct. Et rien n'expliquait **pourquoi**
l'architecture hexagonale, alors que c'est le sujet de la soutenance.

**Décision.**
- **Nos choix** (page d'accueil) : quatre parties de cinq minutes, une par personne, au format « retenu,
  écarté, pourquoi ». Chaque partie a cinq écrans, du plus simple au plus technique. Le script est dans
  `SOUTENANCE.md`.
  *Révision (2026-12-14)* : les consignes demandent d'expliquer l'architecture, les design patterns et
  les tests. Les quatre parties suivent désormais l'ordre du cours : l'architecture (pourquoi, puis
  comment), les design patterns (ADR-023), les tests et le bilan (ADR-024).
  *Révision (2026-12-15)* : la soutenance dure quinze minutes en tout. Chaque partie passe à quatre
  écrans, et chacune montre du code : la première présente les packages, un port et son adapter, et le
  test d'architecture. L'écran de comparaison reprend les cinq architectures du cours (REST,
  événementielle, MCP, en couches, hexagonale), rangées selon la question à laquelle elles répondent.
  *Révision (2026-12-15, ter)* : REST quitte ce tableau. Le groupe le présente comme une norme d'échange
  (la forme de l'Adapter IN), pas comme une architecture ; il est traité en partie 2. L'événementielle y
  est marquée « Retenue » (ADR-026).
  *Révision (2026-12-15, bis)* : la présentation dure dix minutes, suivies de cinq minutes de questions.
  Chaque partie passe à trois écrans. Les écrans n'affichent plus que des mots-clés : l'explication est
  orale. Le contenu retiré (le prix des mappers, le détail d'Adapter, l'intérêt des tests) devient des
  réponses préparées aux questions.
- **Démo guidée** : les dix scénarios, groupés par ce qu'ils montrent de l'architecture. Chaque
  lancement recharge d'abord les données de départ.
- **Manipulation libre** : les écrans de gestion, l'horloge et le scheduler. Le trajet de la dernière
  requête y est masqué par défaut.
- À part, **Pour le groupe** : l'architecture expliquée en six étapes, autour d'un hexagone cliquable. La
  soutenance présente nos choix, elle ne fait pas un cours : cet espace sert à se préparer.

**Justification.**
- Recharger les données avant chaque scénario le rend **reproductible**, quel que soit l'ordre ou ce qui
  a été fait avant.
- Le coût de l'architecture est présenté aussi : un choix se défend en montrant ses limites.

**Alternatives écartées.** Deux jeux de données séparés, un pour la démo et un pour la manipulation : il
faudrait deux bases côté API pour un simple confort de présentation.

**Conséquences.**
- Lancer un scénario **efface** ce qui a été créé en manipulation libre. Le front le dit.
- « Et si on change ? » est un **raisonnement**, pas une mesure : ces changements n'ont pas été codés.

---

## ADR-022 — Les logs sont dans les adapters
*Date : 2026-12-11*

**Contexte.** L'API n'écrivait rien quand elle recevait une requête. Pour comprendre un problème, et pour
montrer en soutenance où une demande s'arrête, il faut une trace côté serveur.

**Décision.**
- **Adapter IN** : `RequestLoggingFilter` écrit la requête reçue, puis le statut et la durée de la réponse.
  `RestExceptionHandler` écrit chaque refus, avant le domaine ou par le domaine.
- **Adapters OUT** : chaque enregistrement écrit une ligne.
- **Domaine** : aucun log.
- Les lectures (`GET`) sont au niveau `DEBUG`, donc masquées par défaut : le front en envoie trois après
  chaque action.

**Justification.**
- Un logger (SLF4J) est une bibliothèque technique : l'importer dans le domaine casserait l'ADR-002, et
  `ArchitectureTest` échouerait.
- Les refus affichent le **nom de l'exception**, pas son message : le message peut contenir un numéro de
  permis, une donnée personnelle qui n'a rien à faire dans un fichier de logs.

**Alternatives écartées.**
- *Activer les logs SQL d'Hibernate* : très bavard, et on y lit des tables, pas des actions métier.
- *Un Port OUT de journalisation* : utile si le métier exigeait un historique. Ici, c'est un besoin
  technique.

**Conséquences.** La ligne « Enregistrement en base » est écrite avant la validation de la transaction.
Si celle-ci échoue ensuite, la ligne existe alors que rien n'est enregistré.

---

## ADR-023 — Les design patterns retenus, et ceux écartés
*Date : 2026-12-14*

**Contexte.** Le cours présente les design patterns du « Gang of Four » (slides 49 à 68). Les consignes de
soutenance demandent d'expliquer ceux que nous utilisons, avec le pourquoi et le comment.

**Décision.** Un pattern n'est utilisé que s'il répond à un problème du projet :

| Problème | Pattern | Où |
|---|---|---|
| Brancher Spring Data sur notre interface | Adapter | `ContractPersistenceAdapter` et les deux autres adapters OUT |
| Avoir la bonne horloge selon le contexte | Factory | `DomainConfiguration` et le profil `demo` |
| Changer d'horloge sans toucher au métier | Strategy | `Clock`, reçue par `ContractService` |
| Tracer chaque requête sans modifier les contrôleurs | Template Method, Chain of Responsibility | `RequestLoggingFilter` |
| Une transaction autour de chaque action | Proxy | `@Transactional` |
| Un seul service partagé | Singleton | Les beans Spring |

**Justification.**
- Les trois premiers sont **écrits par nous**. Les trois derniers sont **fournis par Spring** : nous les
  utilisons sans les réécrire.
- Adapter est le pattern de base de l'architecture hexagonale (ADR-001).
- L'horloge interchangeable permet de tester le temps sans attendre (ADR-018).

**Alternatives écartées.**
- **State** pour les états du contrat : une classe par état, soit cinq classes, pour des transitions
  simples. Des méthodes `start`, `cancel`, `markLate`… qui vérifient l'état suffisent.
- **Builder** : nos objets sont des records ou des classes simples, construits en une ligne.
- **Observer** pour la panne : l'annulation des contrats doit se faire tout de suite, dans la même
  transaction (ADR-019).
- **Singleton classique** (constructeur privé, `getInstance()`) : il empêcherait de créer un service neuf
  dans chaque test.

**Conséquences.** Si les états du contrat prennent des comportements très différents, le pattern State
redeviendra intéressant.

**Révision (2026-12-15).** Deux patterns s'ajoutent, sans rien retirer :
- **Chain of Responsibility** compte désormais deux maillons écrits par nous : `RequestLoggingFilter`, puis
  `ApiTokenFilter`, qui peut arrêter la chaîne (ADR-025) ;
- **Observer** est retenu pour **prévenir** le client d'une annulation, par un événement (ADR-026), puis
  aussi d'une réservation confirmée et d'un retard (ADR-027). Il reste
  écarté pour **décider** l'annulation lors d'une panne, qui doit se faire dans la même transaction.

---

## ADR-024 — Stratégie de test : un métier testé seul, avec des faux écrits à la main
*Date : 2026-12-14*

**Contexte.** Le métier annonce que les règles vont changer. Le cours (slides 69 à 74) distingue les tests
unitaires, qui isolent une fonction, et les tests d'intégration, qui testent un processus complet.

**Décision.**
- **Tests unitaires du domaine**, sans Spring, rangés dans le même package que la classe testée. Ils
  couvrent les cas nominaux, limites et d'exception.
- Les Ports OUT y sont remplacés par des **faux écrits à la main** (`InMemoryContractRepository`…), et
  l'horloge par `Clock.fixed`.
- **Peu de tests d'intégration** (`ApiIntegrationTest`), avec Spring, `MockMvc` et la base H2 : le trajet
  complet et les codes de réponse.
- Un **test d'architecture** vérifie le sens des dépendances (ADR-008).

**Justification.**
- Les tests unitaires tournent en une fraction de seconde : on les lance après chaque modification.
- Un faux repository vérifie le **résultat** (l'état du contrat), pas la suite des appels. Il est lisible
  et sert à tous les tests d'un service.
- H2 est recréée à chaque lancement : les tests d'intégration ne dépendent d'aucune base externe.

**Alternatives écartées.**
- **Mockito** pour les Ports OUT : utile pour vérifier qu'un appel a eu lieu, mais chaque test devrait
  reprogrammer les réponses. Nos tests portent sur l'état final.
- **Tout tester par l'API** : plus lent, et un échec ne dit pas quelle règle est cassée.

**Conséquences.** Les faux doivent suivre les ports : ajouter une méthode à `ContractRepository` oblige à
l'écrire aussi dans `InMemoryContractRepository`.

---

## ADR-025 — Une API RESTful : les cinq règles du cours
*Date : 2026-12-15*

**Contexte.** Le groupe présente l'API comme **RESTful**. Le cours emploie REST et RESTful pour la même
chose et résume le style en cinq règles ([Cours] slide 11). Le bilan de l'ADR-016 montrait trois écarts :
des verbes dans les adresses (`/cancel`, `/return`, `/breakdown`), aucun lien entre ressources (règle 4),
aucun jeton d'authentification (règle 5).

**Décision.**

| Verbe et URL | Port IN appelé |
|---|---|
| `GET`, `POST` `/api/v1/customers`, `GET /api/v1/customers/{id}` | `FindCustomerUseCase`, `CreateCustomerUseCase` |
| `GET /api/v1/customers/{id}/contracts` | `FindContractUseCase.findByCustomer` |
| `GET`, `POST` `/api/v1/vehicles`, `GET /api/v1/vehicles/{registrationNumber}` | `FindVehicleUseCase`, `CreateVehicleUseCase` |
| `GET /api/v1/vehicles/{registrationNumber}/contracts` | `FindContractUseCase.findByVehicle` |
| `PATCH /api/v1/vehicles/{registrationNumber}` `{"state": "BROKEN_DOWN"}` | `DeclareVehicleBrokenDownUseCase` |
| `GET`, `POST` `/api/v1/contracts`, `GET /api/v1/contracts/{id}` | `FindContractUseCase`, `CreateContractUseCase` |
| `PATCH /api/v1/contracts/{id}` `{"state": "CANCELLED"}` | `CancelContractUseCase` |
| `PATCH /api/v1/contracts/{id}` `{"state": "COMPLETED"}` | `ReturnVehicleUseCase` |

- **Règles 1 et 2** : plus aucun verbe dans les adresses métier. Un changement d'état est un `PATCH` sur la
  ressource, avec la représentation de l'état voulu ([Cours] slide 13 : mise à jour partielle).
- **Règle 4** : chaque réponse porte un champ `links` (`self`, et `customer`, `vehicle` ou `contracts`),
  construit par les mappers REST à partir de `ApiPaths`.
- **Règle 5** : chaque requête vers `/api/` doit porter `Authorization: Bearer <jeton>`. `ApiTokenFilter`
  la vérifie avant le contrôleur et répond **401** sinon. Le jeton vient de `api.token`, lui-même lu dans la
  variable d'environnement `API_TOKEN`, avec `location-auto-demo` par défaut pour la démonstration.

**Justification.**
- L'objection de l'ADR-016 contre `PATCH` (« le client pourrait demander n'importe quelle transition »)
  tombe avec la validation à deux niveaux (ADR-005) : `ContractStateRequest` n'accepte que `CANCELLED` et
  `COMPLETED` (400 sinon), et le domaine refuse toute transition interdite (409). Le client exprime un état
  voulu ; le serveur reste seul juge.
- Les liens évitent au client de reconstruire les adresses à partir des identifiants.
- Le jeton est vérifié dans l'Adapter IN, par un filtre : le domaine n'en sait rien (ADR-002), et le filtre
  ajoute un maillon à la chaîne de responsabilité (ADR-023).
- `MessageDigest.isEqual` compare en temps constant : le temps de réponse ne révèle pas le jeton.

**Alternatives écartées.**
- **Garder les actions** (`POST /contracts/{id}/cancel`) : lisible, mais contraire aux règles 1 et 2 que le
  groupe annonce respecter.
- **Une ressource « annulation »** (`POST /contracts/{id}/cancellations`) : RESTful aussi, mais elle crée
  une ressource qui n'existe pas dans le métier.
- **Spring HATEOAS** pour les liens : une dépendance de plus pour trois liens par réponse.
- **Spring Security** pour le jeton : la bonne solution pour de vrais comptes utilisateurs, mais trop
  lourde pour un jeton unique.

**Conséquences.**
- L'API atteint le **niveau 3** du modèle de Richardson au sens du cours (liens entre ressources). Les liens
  vers les actions possibles selon l'état (HATEOAS strict) ne sont pas fournis.
- Ouvrir `/api/v1/vehicles` dans un navigateur renvoie **401** : c'est attendu. Le front envoie le jeton,
  réglé dans `js/config.js`.
- Une réponse 401 ne porte pas d'en-têtes CORS : si le jeton du front est faux, le navigateur affiche
  « API injoignable », et le front le signale.
- Les routes `/api/v1/demo/...` gardaient d'abord des verbes. *Révision (2026-12-16)* : elles suivent
  désormais les mêmes règles, chaque action devenant une ressource : `PATCH /demo/clock`
  `{"daysAhead": n}` (valeur absolue, donc idempotente), `POST /demo/scheduler-runs` (201, le rapport du
  passage), `POST /demo/resets` (204). L'API n'a plus d'exception à justifier devant le jury.
- Un seul jeton partagé, sans comptes utilisateurs : de vrais comptes se brancheraient dans l'Adapter IN,
  sans toucher au domaine.

---

## ADR-026 — Un événement pour prévenir le client d'une annulation
*Date : 2026-12-15*

**Contexte.** Un contrat peut être annulé sans que le client agisse : panne du véhicule, véhicule non rendu
par le client précédent. Le client doit être prévenu. Le cours présente l'architecture événementielle
([Cours] slides 18 à 22) : un écrivain publie un événement dans une file, sans connaître ses lecteurs ; un
lecteur le traite de façon asynchrone. Le groupe veut l'utiliser, simplement.

**Décision.**
- Le domaine définit l'événement `ContractCancelledEvent` (un record : identifiant du contrat, du client,
  immatriculation, raison) et le Port OUT `ContractEventPublisher`.
- `ContractService` et `VehicleService` publient un événement **à chaque annulation**, avec sa raison :
  `CUSTOMER_REQUEST`, `VEHICLE_BROKEN_DOWN` ou `VEHICLE_NOT_RETURNED`.
- L'écrivain est un Adapter OUT, `SpringContractEventPublisher`, qui utilise la file interne de Spring
  (`ApplicationEventPublisher`).
- Le lecteur est un Adapter IN, `CustomerNotificationListener`, annoté `@Async` (asynchrone) et
  `@TransactionalEventListener` (appelé seulement après la validation de la transaction). Il écrit la
  notification dans les logs, à la place d'un vrai e-mail.

**Justification.**
- Le métier annonce un fait sans savoir comment on prévient : ajouter un SMS ou des statistiques revient à
  ajouter un lecteur, sans toucher au domaine.
- `@TransactionalEventListener` évite de prévenir d'une annulation qui serait finalement annulée.
- `@Async` : la réponse HTTP n'attend pas la notification, et un échec de l'envoi n'annule pas
  l'annulation.
- L'**annulation** reste synchrone, dans la même transaction que la panne (ADR-019) : l'événement sert à
  prévenir, pas à décider.

**Alternatives écartées.**
- **Appeler un service d'e-mail depuis le domaine** : le métier dépendrait d'une technique, et la réponse
  attendrait l'envoi.
- **Une file externe (RabbitMQ, Kafka)** : la bonne solution entre plusieurs applications, mais un serveur
  de plus à installer pour une seule application.
- **Rendre l'annulation elle-même événementielle** : un véhicule en panne pourrait garder, un moment, des
  contrats en attente.

**Conséquences.**
- Pas de file de rejet (slide 22) : une notification en échec est perdue. Une file externe l'apporterait,
  en ne changeant que l'Adapter OUT.
- La notification est écrite dans la console : elle se voit pendant la démonstration.
- Les tests unitaires utilisent un faux écrivain, `RecordingEventPublisher`, qui garde les événements dans
  une liste.

---

## ADR-027 — Deux événements de plus : réservation confirmée et retard
*Date : 2026-12-15*

**Contexte.** ADR-026 ne prévient le client que d'une annulation. Deux autres moments le concernent : la
création de sa réservation, et le passage de son contrat en retard, décidé la nuit par le planificateur,
sans qu'il agisse. Le groupe veut que l'événementiel couvre ces cas, en restant simple.

**Décision.**
- Deux records de plus dans `domain/event` : `ContractConfirmedEvent` (avec les dates de la réservation)
  et `ContractLateEvent` (avec la date de fin dépassée).
- Les trois événements implémentent une interface scellée, `ContractEvent` (`sealed … permits`), qui
  donne l'identifiant du contrat, du client et l'immatriculation.
- Le Port OUT devient `publish(ContractEvent event)` : un seul port pour tous les événements.
- `ContractService` publie `ContractConfirmedEvent` dans `create` et `ContractLateEvent` dans
  `checkLateContracts`, juste après l'enregistrement.
- `CustomerNotificationListener` a une méthode par type d'événement : `confirmReservation`,
  `remindLateReturn`, `notifyCancellation`. Spring choisit la méthode selon le type publié.
- Le log de l'écrivain devient générique : « Événement publié : `<type>` pour le contrat n°… ».

**Justification.**
- Le retard est le cas le plus utile : comme l'annulation, il change l'état du contrat sans action du
  client.
- Un type par événement : chaque lecteur reçoit exactement ses données, et le tri par type joue le rôle
  d'une file par type d'événement ([Cours] slide 21).
- `sealed` : la liste des événements est fermée et visible en un coup d'œil.
- Un seul port : ajouter un événement n'ajoute pas de méthode au port, ni à l'écrivain.

**Alternatives écartées.**
- **Un seul record avec un champ « type »** : des champs vides selon le type (pas de raison pour une
  confirmation, pas de dates pour une annulation).
- **Une méthode par événement dans le port** : l'écrivain grossirait à chaque nouvel événement.
- **Un événement au démarrage d'un contrat** : le client vient chercher le véhicule, il est déjà au
  courant.

**Conséquences.**
- `SpringContractEventPublisher` n'a pas changé de rôle, seulement de type de paramètre.
- `RecordingEventPublisher` garde tous les événements et les filtre par type
  (`events(ContractLateEvent.class)`).
- Deux tests unitaires et deux tests d'intégration de plus : 50 tests (30 unitaires, 3 d'architecture,
  17 d'intégration). Un test d'intégration s'est ajouté ensuite pour l'horloge de démonstration (ADR-025) :
  51 tests, dont 18 d'intégration.
