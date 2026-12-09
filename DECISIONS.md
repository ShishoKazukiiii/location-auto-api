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
| [ADR-003](#adr-003--langue-du-code--métier-en-français-technique-en-anglais) | Langue : métier en français, technique en anglais | Acceptée |
| [ADR-004](#adr-004--socle-technique--java-21-spring-boot-4-maven) | Socle : Java 21, Spring Boot 4, Maven | Acceptée |
| [ADR-005](#adr-005--choix-des-dépendances-et-de-leurs-scopes) | Choix des dépendances et de leurs scopes | Acceptée |
| [ADR-006](#adr-006--validation-sur-deux-niveaux) | Validation sur deux niveaux | Acceptée |
| [ADR-007](#adr-007--pas-de-lombok-pour-linstant) | Pas de Lombok pour l'instant | Acceptée |
| [ADR-008](#adr-008--maven-wrapper-fixé-en-3915) | Maven Wrapper fixé en 3.9.15 | Acceptée |
| [ADR-009](#adr-009--garantir-lisolation-du-domaine) | Garantir l'isolation du domaine | **À décider** |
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

**Contexte.** Il faut décider si les objets métier (`Vehicule`, `Client`, `Contrat`) peuvent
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
- Le modèle métier ne doit pas épouser la forme des tables (ex. une `Periode` métier capable
  de détecter un chevauchement, là où la table n'a que deux colonnes de dates).

**Alternatives écartées.** Annoter directement le domaine avec JPA : plus rapide à écrire,
défendable sur un petit CRUD, mais contraire au cours et dangereux pour nos invariants.

**Conséquences.** Un modèle de persistance séparé (`VehiculeEntity`…) et des mappers
(slide 45) : un peu de duplication, assumée.

---

## ADR-003 — Langue du code : métier en français, technique en anglais
*Date : 2026-12-01*

**Contexte.** Le sujet et le métier s'expriment en français (client, véhicule, contrat, « en
panne », « en retard »…). Le vocabulaire technique Java/Spring est en anglais.

**Décision.** Les **concepts métier** sont nommés en français (`Vehicule`, `Contrat`,
`EtatContrat`, `declarerEnPanne()`) ; les **concepts techniques** restent en anglais
(`Repository`, `Controller`, `Adapter`, `Mapper`, `UseCase`). Pas d'accents dans les
identifiants Java.

**Justification.**
- [Evans] *Ubiquitous Language* (langage omniprésent) : le code doit parler la langue du métier,
  pour qu'un expert métier et un développeur emploient exactement les mêmes mots.
- Garder les termes techniques en anglais respecte les conventions de l'écosystème et permet de
  distinguer d'un coup d'œil ce qui est métier de ce qui est technique.
- Pas d'accents : Java les accepte, mais ils posent des problèmes d'encodage et de saisie.

**Alternatives écartées.** Tout en anglais (traduction permanente entre le métier et le code,
risque de contresens) ; tout en français (`DepotVehicule`, `ControleurRest`… inhabituel et
peu lisible pour un développeur Java).

---

## ADR-004 — Socle technique : Java 21, Spring Boot 4, Maven
*Date : 2026-12-01*

**Décision.** Java **21**, Spring Boot **4.2.0**, build **Maven** avec le **Maven Wrapper**,
packaging **jar**, configuration en `application.properties`. Group `org.imt`, package racine
`org.imt.locationautoapi`. Projet généré par Spring Initializr.

**Justification.**
- **Java 21** : version LTS (support long terme). Spring Boot 3+ exige au minimum Java 17
  (passage de `javax.*` à `jakarta.*`). La version du `pom.xml` doit correspondre au JDK utilisé.
- **Spring Boot 4.2.0** : version stable la plus récente, proposée par Initializr. Le projet
  était passé temporairement en 4.0.3 pendant la recherche de l'erreur d'import (voir ADR-008) ;
  une fois la vraie cause corrigée, on est revenu en 4.2.0. La branche la plus récente reçoit les
  correctifs de sécurité le plus longtemps, alors que la 4.0 arrive plus tôt en fin de support.
  Changer de version tient en une ligne grâce au parent (ADR-005) ; on vérifie ensuite avec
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

## ADR-005 — Choix des dépendances et de leurs scopes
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
| `spring-boot-starter-validation` | compile | Hibernate Validator (`@NotBlank`, `@Past`, `@Valid`) | **Adapter IN** — validation des DTO (voir ADR-006) |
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

## ADR-006 — Validation sur deux niveaux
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
  quelqu'un appelle le validateur. Un `new Vehicule(null, …)` passerait. Les règles du domaine,
  elles, s'appliquent **toujours**, quel que soit l'appelant (REST, batch, test).

---

## ADR-007 — Pas de Lombok pour l'instant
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

## ADR-008 — Maven Wrapper fixé en 3.9.15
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

## ADR-009 — Garantir l'isolation du domaine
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
