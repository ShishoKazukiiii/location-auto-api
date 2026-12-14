# Soutenance — le script

Quatre personnes, cinq minutes chacune. Ce document est pour le groupe : il n'est pas montré.

Le sujet demande de « présenter et justifier vos choix ». On ne fait donc pas un cours sur
l'hexagone : à chaque étape, on dit **ce qu'on a choisi, ce qu'on a écarté, et pourquoi**.

| Partie | Thème | Difficulté | Pourquoi |
|---|---|---|---|
| 1 | Le besoin et l'architecture | Moyenne | Peu de manipulation, mais c'est elle qui pose l'argument principal |
| 2 | Les règles de location | Moyenne | Concret et visuel, deux lancements en direct |
| 3 | L'API et la base | **Élevée** | Trois lancements avec la console, et les questions les plus techniques |
| 4 | Le temps et le bilan | Moyenne à élevée | Deux lancements, puis la conclusion |

## Le fil commun : cinq écrans par partie

Chaque partie va **du plus simple au plus technique**. Le premier écran se comprend sans rien connaître au
code. Chaque écran répond à une question que le précédent a fait naître.

| Partie | L'idée simple | Nos choix | Dans le code | La preuve |
|---|---|---|---|---|
| 1 | Le besoin, puis l'appareil et l'adaptateur (écrans 1 et 2) | Trois architectures (3) | Le port et l'adapter (4) | Le test d'architecture (5) |
| 2 | Les questions du vendeur (1) | La vie du contrat, nos décisions (2 et 3) | `Period` et `Contract` (4) | Deux lancements (5) |
| 3 | Trois langues (1) | Deux refus, quatre choix (2 et 3) | Le contrôleur et les erreurs (4) | Trois lancements et la console (5) |
| 4 | L'histoire du retard (1) | Nos limites et le bilan (4 et 5) | Le planificateur et l'horloge (2) | Deux lancements (3) |

La partie 4 montre sa preuve plus tôt, pour finir la soutenance sur le bilan.

## Comment lire ce script

- Le texte en citation est **à dire**. Ne le récitez pas mot à mot : gardez les idées et leur ordre,
  avec vos propres mots.
- **[Écran]**, **[Clic]** et **[Pause]** sont des gestes, à ne pas lire.
- Avant chaque lancement, annoncez ce qui va se passer. Le jury sait alors quoi regarder.
- Chaque lancement ouvre « Démo guidée ». Un clic sur **« Nos choix »** ramène à l'écran où l'on était.

**Qui est qui à l'écran.** Les résultats affichent des numéros et des immatriculations, pas des prénoms :

| Dans le script | À l'écran |
|---|---|
| Le contrat d'Alice, sur la Renault Clio | contrat n°5, AA-111-AA |
| Le contrat de David, sur la Citroën C3 | contrat n°4, CC-333-CC |
| Le contrat d'Emma, sur la Toyota Yaris | contrat n°7, DD-444-DD |

---

## Partie 1 — Le besoin et l'architecture

**L'idée à faire passer :** les règles vont bouger, donc on les protège.

### 0:00 — Le besoin

**[Écran 1]** « Trois notions, et des règles qui les croisent »

> Bonjour à tous. Nous allons vous présenter notre solution pour la gestion des locations automobiles. Je
> commence par le besoin et notre choix d'architecture. Puis nous verrons les règles de location, l'API et
> la base, et enfin la gestion du temps et notre bilan.
>
> Le métier nous a donné trois notions : des clients, des véhicules, et des contrats qui les relient.
> Trois points nous ont marqués. Le métier dit lui-même qu'il manque sûrement des règles : elles vont donc
> bouger. Un retard arrive sans que personne n'agisse. Et on nous demande un modèle facile à faire évoluer.
>
> Notre priorité est donc de pouvoir changer une règle sans toucher au reste.

### 0:55 — L'idée, sans technique

**[Clic]** flèche droite. **[Écran 2]** « Nos règles ignorent d'où vient la demande… »

> Pour y arriver, pensez à un appareil que vous emportez en voyage. Vous ne changez pas l'appareil selon le
> pays, vous changez l'adaptateur.
>
> Ici, l'appareil, ce sont nos règles de location. À gauche, ce qui pose une question : le site web, ou un
> planificateur. À droite, ce qui retient la réponse : la base. Si un jour nous changeons de base, nous
> changeons l'adaptateur, pas les règles.

### 1:35 — La comparaison

**[Clic]** flèche droite. **[Écran 3]** « Nous avons comparé trois architectures »

> Cette idée porte un nom : l'architecture hexagonale. Avant de la retenir, nous l'avons comparée à deux
> autres.
>
> L'architecture en couches demande moins de classes, et elle aurait fonctionné. Mais le métier y dépend de
> la couche du dessous, celle qui parle à la base. Nous avons préféré l'inverse.
>
> Les microservices découpent l'application en plusieurs. Mais nos règles croisent les trois notions :
> quand une voiture tombe en panne, il faut annuler ses contrats. Il faudrait passer par le réseau, là où
> un simple appel Java suffit.

### 2:35 — Dans le code

**[Clic]** flèche droite. **[Écran 4]** « Dans le code, c'est la base qui s'adapte au métier »

> Concrètement, voici comment on obtient cet « inverse ». En haut, une interface Java, écrite par le métier.
> Elle dit : j'ai besoin de retrouver des contrats et d'en enregistrer. Elle ne dit pas comment. C'est ce
> qu'on appelle un port.
>
> En bas, la classe qui parle à la base. Elle implémente cette interface : c'est l'adaptateur de tout à
> l'heure. C'est donc la base qui dépend du métier. Sur le schéma, les flèches vont toutes vers le centre.

### 3:30 — La preuve

**[Clic]** flèche droite. **[Écran 5]** « L'isolation du métier est testée, pas promise »

> Reste une question : comment être sûrs que cela reste vrai ? Rien n'empêche un développeur pressé
> d'importer Spring au milieu des règles.
>
> Nous avons donc écrit un test qui lit les imports de nos classes. À gauche, nous avons fait l'essai : nous
> ajoutons un import interdit dans la classe Contract. Le test échoue, et il désigne le fichier et la ligne
> fautive.
>
> Nous aurions pu séparer le projet en plusieurs modules. La garantie serait plus forte, mais le projet plus
> lourd. Pour trois notions, un test suffit.

### 4:30 — Transition

> Nous avons donc un cœur protégé. Voyons ce qu'il contient : les règles de location.

**À maîtriser :** ADR-001, 002, 008, 009.

### Questions probables

- **N'est-ce pas trop pour trois notions ?** Pour de la simple saisie, si. Ici, les règles se croisent,
  dépendent du temps et vont évoluer.
- **Pourquoi pas ArchUnit ?** Nos trois règles tiennent dans un test court, sans dépendance de plus. Si
  elles se multiplient, on passera à ArchUnit.
- **Pourquoi les ports sont-ils dans le domaine ?** Parce que c'est le domaine qui exprime son besoin.
  S'ils étaient rangés avec la base, le métier dépendrait d'elle.
- **Quelle différence entre un port et un adapter ?** Le port est une interface : il dit ce qu'il faut
  faire. L'adapter est une classe : il dit comment, avec une technologie précise.
- **Pourquoi pas une architecture en couches ?** Elle aurait fonctionné. Mais le métier y dépend de la
  couche du dessous. Comme nos règles vont évoluer, nous avons préféré que ce soit la base qui dépende du
  métier.
- **Pourquoi pas des microservices ?** Nous sommes une seule équipe, avec trois notions très liées. Une
  panne modifie le véhicule et annule ses contrats : aujourd'hui, une seule transaction couvre tout. Avec
  deux services, le véhicule pourrait être en panne alors que ses contrats restent actifs.
- **Et REST ?** Nous l'utilisons. REST définit comment on appelle l'application, pas comment on range les
  règles. C'est notre entrée.
- **Et l'architecture événementielle ?** Elle sert aux traitements asynchrones. Nous voulons annuler les
  contrats tout de suite, dans la même transaction que la panne. S'il fallait prévenir un autre système,
  nous ajouterions une file côté sortie.
- **Et MCP ?** Il expose une application à des agents IA. Ce n'est pas demandé, mais ce serait une entrée
  de plus.

### Pour bien répondre sur les autres architectures

Le cours en présente cinq : REST, événementielle, MCP, en couches et hexagonale (slide 4). **Les
microservices n'y sont pas** : c'est nous qui les avons ajoutés à la comparaison.

**La phrase qui résume tout :** REST, les événements et MCP sont des façons de communiquer avec
l'application. Pour organiser l'intérieur, le vrai choix était entre les couches et l'hexagonale.

| | En couches | Hexagonale |
|---|---|---|
| Sens des dépendances | Présentation → Métier → Infrastructure | Entrées → Métier ← Sorties |
| Qui dépend de qui ? | Le métier dépend de la couche du dessous | La base s'adapte à l'interface du métier |
| Point fort | Standard, facile à comprendre (slide 38) | Le métier ne dépend d'aucune technologie |

**Deux pièges à éviter :**
- Ne pas dire que les couches sont mal découplées. Le cours y recommande des mappers (slide 35), et
  présente l'hexagonale comme « la suite logique du modèle en couche » (slide 40).
- Ne pas opposer microservices et hexagonale. Les microservices découpent le système en plusieurs
  applications, l'hexagonale organise l'intérieur d'une application. Un microservice peut être hexagonal.

---

## Partie 2 — Les règles de location

**L'idée à faire passer :** une règle est écrite à un seul endroit, et aucun appelant ne la contourne.

### 0:00 — Les questions du vendeur, sans technique

**[Écran 1]** « Avant d'accepter une location, le métier pose quatre questions »

> Merci. Je vais vous présenter le cœur de l'application. Mettez-vous à la place d'un vendeur au comptoir.
> Un client veut une voiture. La location est-elle bien à venir ? Le client est-il connu ? La voiture
> est-elle en état ? Est-elle libre ces jours-là ?
>
> Au premier « non », on refuse, et rien n'est enregistré. Si tout est bon, le contrat est créé en attente.
> Ces questions sont posées à un seul endroit : personne ne peut passer à côté.

### 0:50 — La vie du contrat

**[Clic]** flèche droite. **[Écran 2]** « Un contrat ne change d'état que par une action autorisée »

> Que devient ensuite ce contrat ? Le jour du départ, il passe en cours. Si le client rend la voiture, il est
> terminé. S'il ne la rend pas à temps, il est en retard, puis terminé au retour. Et tant qu'il est en
> attente, il peut être annulé.
>
> Ces flèches sont les seuls chemins possibles. Un contrat terminé ne redevient jamais en attente.

### 1:35 — Nos décisions

**[Clic]** flèche droite. **[Écran 3]** « Là où la demande était ouverte, nous avons tranché »

> La demande laissait des cas ouverts. En voici deux.
>
> Une voiture n'est pas rendue, et un autre client l'a réservée juste après. Quand annuler son contrat ?
> Nous avons choisi le jour où il devait démarrer, et pas dès le premier jour de retard, car la voiture peut
> encore revenir à temps.
>
> Second cas : une voiture tombe en panne pendant une location. Les contrats en attente sont annulés, comme
> demandé. Le contrat en cours continue, parce que le client a déjà la voiture.

### 2:25 — Dans le code

**[Clic]** flèche droite. **[Écran 4]** « Dans le code, chaque règle est là où se trouve l'information »

> Où sont écrites ces règles ? Chacune est dans la classe qui possède l'information.
>
> Prenons la question « la voiture est-elle libre ? ». La classe Period connaît deux dates : elle sait dire
> si deux périodes ont un jour en commun. C'est la zone rouge du dessin.
>
> Et pour la vie du contrat, regardez la méthode start. Elle vérifie d'abord que le contrat est en attente,
> et change son état seulement après. Il n'existe pas de méthode pour choisir un état librement. Voilà
> pourquoi nos flèches sont les seuls chemins.

### 3:10 — La preuve

**[Clic]** flèche droite. **[Écran 5]** « Ces règles se vérifient sans démarrer l'application »

> Ces règles ne dépendent ni du web ni de la base. Dans nos tests, une simple liste en mémoire remplace la
> base. Voyons-les aussi sur l'application réelle.
>
> Bruno a une Peugeot 208 en ce moment. Chloé demande la même voiture, sur des jours communs.

**[Clic]** « Lancer en direct » sur « Un véhicule, un seul client par période ». **[Pause]**

> Refusée. À droite, on voit que la demande s'est arrêtée dans le domaine.

**[Clic]** « Nos choix », puis « Lancer en direct » sur « Une panne annule les contrats en attente ».

> Maintenant, Alice a réservé une Renault Clio, et nous déclarons cette Clio en panne. **[Pause]** Une seule
> action, sur le véhicule. Et le contrat d'Alice, le numéro 5, a été annulé automatiquement.

### 4:40 — Transition

> Ces règles ne savent rien du web ni de la base. Comment les relie-t-on au reste ? C'est la partie suivante.

**À maîtriser :** ADR-005, 012, 020 ; les classes `Contract`, `Period`, `ContractService`.

### Questions probables

- **Où est la règle du chevauchement ?** `Period` sait comparer deux périodes. `Contract` sait s'il occupe
  encore le véhicule. `ContractService` pose la question à chaque contrat du véhicule.
- **Comment testez-vous sans base ?** Le domaine demande un `ContractRepository`, qui est une interface.
  Dans les tests, on lui donne `InMemoryContractRepository`, une version en mémoire.
- **Pourquoi un contrat garde-t-il l'identifiant du client et pas le client ?** On ne charge que le
  nécessaire, et chaque information n'existe qu'à un endroit.
- **Si une location finit le 27, peut-on en commencer une autre le 27 ?** Non, les deux jours sont inclus :
  la voiture est encore louée ce jour-là.

---

## Partie 3 — L'API et la base

**L'idée à faire passer :** l'entrée et la sortie traduisent, elles ne décident pas.

### 0:00 — Trois langues, sans technique

**[Écran 1]** « Le site, le métier et la base ne parlent pas la même langue »

> Merci. Mon rôle est de vous montrer comment on relie ces règles au reste : le site d'un côté, la base de
> l'autre.
>
> Regardez une même réservation. Le site envoie du texte. Le métier manipule un contrat. La base range une
> ligne dans un tableau. C'est la même information, dans trois langues. Il faut donc un traducteur de chaque
> côté. Et un bon traducteur ne donne pas son avis : il traduit, et c'est le métier qui décide.

### 0:45 — Deux façons de dire non

**[Clic]** flèche droite. **[Écran 2]** « Une demande mal écrite et une demande refusée… »

> Cela donne deux façons de dire non. Si la date est illisible, la demande s'arrête à l'entrée : c'est le code
> 400. Inutile de déranger le métier pour une faute de saisie. Si la demande est bien écrite, mais que la
> voiture est en panne, elle arrive jusqu'au métier, et c'est lui qui refuse : c'est le code 409. Enfin, si
> tout va bien, elle va jusqu'à la base : code 201.

### 1:25 — Nos choix techniques

**[Clic]** flèche droite. **[Écran 3]** « Quatre choix pour que l'API et la base évoluent séparément »

> Quatre choix en découlent. Je m'arrête sur deux.
>
> Les adresses, d'abord. Pour annuler un contrat, l'adresse porte le nom de l'action : cancel. Laisser
> l'appelant modifier le champ « état » serait plus classique en REST. Mais il pourrait demander n'importe
> quel état, alors que seuls certains chemins sont permis. Nous assumons cet écart.
>
> Ensuite, la transaction. Une panne modifie un véhicule et plusieurs contrats. Si une écriture échoue, tout
> doit être annulé. La transaction entoure donc l'action entière, à l'entrée. Sinon, on pourrait avoir une
> voiture en panne avec des contrats toujours actifs.

### 2:20 — Dans le code

**[Clic]** flèche droite. **[Écran 4]** « Dans le code, l'entrée transmet et traduit, elle ne juge pas »

> Voici notre traducteur d'entrée. En haut, le contrôleur. L'annotation Valid vérifie la forme : c'est là que
> naît le 400. Ensuite, il appelle createContractUseCase, qui est une interface du métier, et il traduit la
> réponse. Il n'y a aucun « si la voiture est en panne ».
>
> En bas, la traduction des refus. Le métier ne connaît pas les codes web : il lève une exception Java. C'est
> ici, et seulement ici, qu'elle devient un 409.

### 3:05 — La preuve, avec la console

**[Clic]** flèche droite. **[Écran 5]** « Le trajet se lit dans les logs du serveur ». Console visible.

> Vérifions côté serveur, avec la console. D'abord, la date illisible.

**[Clic]** « Lancer en direct » sur « Une date illisible ». **[Montrer la console]**

> Refus avant le domaine, réponse 400. Le métier n'a pas été appelé.

**[Clic]** « Nos choix », puis « Un véhicule en panne ». **[Montrer la console]**

> Cette fois, refus du domaine. On lit le nom de l'exception, traduite en 409. Et aucune ligne
> « Enregistrement en base ».

**[Clic]** « Nos choix », puis « Une réservation valide ». **[Montrer la console]**

> Enfin, une réservation valide : l'enregistrement en base apparaît, puis la réponse 201.

### 4:40 — Transition

> Jusqu'ici, quelqu'un envoyait toujours une demande. Que se passe-t-il quand personne ne clique ?

**À maîtriser :** ADR-005, 016, 019, 022 ; `ContractController`, `RestExceptionHandler`,
`ContractPersistenceAdapter`.

**Console attendue pour le véhicule en panne** (la ligne `demo/reset` vient du rechargement des données) :

```
Requête reçue : POST /api/v1/demo/reset
Réponse envoyée : 204
Requête reçue : POST /api/v1/contracts
Refus du domaine : VehicleUnavailableException traduite en 409
Réponse envoyée : 409
```

### Questions probables

- **`/cancel` dans une adresse, est-ce bien REST ?** C'est un écart assumé : annuler est une action du
  métier, pas la modification d'un champ. Les créations et les lectures suivent les conventions.
- **Pourquoi la transaction est-elle sur le contrôleur ?** Le domaine ne connaît pas Spring, et une
  transaction par enregistrement laisserait une panne à moitié traitée. Une autre solution serait une
  enveloppe autour de chaque cas d'utilisation : plus pure, mais avec une classe de plus à chaque fois.
- **Pourquoi trois formes pour un contrat ?** `ContractRequest` et `ContractResponse` pour le JSON,
  `Contract` pour les règles, `ContractEntity` pour les tables. Chacun change pour une raison différente.
- **Qui implémente `ContractRepository` ?** `ContractPersistenceAdapter`. L'interface est dans le domaine,
  la classe est côté base : c'est donc la base qui dépend du métier, et pas l'inverse.
- **Comment Spring relie-t-il tout cela ?** `DomainConfiguration` crée les services du domaine et leur
  donne les adapters. Elle assemble, elle ne contient aucune règle.
- **Une date de fin avant le début donne quel code ?** 400, comme un début dans le passé. C'est bien le
  domaine qui refuse, mais la demande est incorrecte en elle-même. Le 409 est réservé à ce qui dépend des
  données existantes. Dans la réponse, le champ `code` indique que le refus vient du domaine.
- **Pourquoi le nom de l'exception dans les logs, et pas son message ?** Le message peut contenir un numéro
  de permis, qui est une donnée personnelle.

---

## Partie 4 — Le temps et le bilan

**L'idée à faire passer :** le temps est une entrée comme une autre, et nous connaissons nos limites.

### 0:00 — L'histoire, sans technique

**[Écran 1]** « Un retard, personne ne le déclare »

> Merci. Prenons un cas concret. Chloé devait rendre sa Citroën hier, et elle ne l'a pas fait. David a
> réservé la même voiture à partir de demain.
>
> Aujourd'hui, Chloé est en retard, mais le contrat de David est maintenu : la voiture peut encore revenir.
> Demain, si elle n'est toujours pas là, il sera annulé. Personne n'aura cliqué. C'est le temps qui fait
> avancer les contrats.

### 0:45 — Dans le code

**[Clic]** flèche droite. **[Écran 2]** « Dans le code, le temps est une entrée comme l'API »

> Comment le programmer ? Avec un planificateur, qui passe chaque nuit. Regardez ce qu'il fait : il appelle
> le métier deux fois, pour repérer les retards, puis pour démarrer les contrats prévus. Il ne contient
> aucune règle. C'est une entrée de l'application, exactement comme l'API.
>
> Nous aurions pu prévoir un bouton pour le vendeur, au moment où il remet les clés. Il pourrait s'ajouter
> plus tard, sans modifier les règles.
>
> En bas, une seule ligne, mais elle compte : le métier demande la date à une horloge qu'on lui fournit. On
> peut donc lui donner la date que l'on veut, et tester demain dès aujourd'hui.

### 1:50 — La preuve

**[Clic]** flèche droite. **[Écran 3]** « Demain, en direct »

> Faisons-le devant vous. Emma a réservé une voiture à partir d'aujourd'hui. Nous déclenchons le
> planificateur.

**[Clic]** « Lancer en direct » sur « Les contrats du jour démarrent ». **[Pause]**

> Son contrat, le numéro 7, vient de démarrer. Maintenant, avançons d'un jour.

**[Clic]** « Nos choix », puis « Lancer en direct » sur « Un retard annule le contrat suivant ». **[Pause]**

> Nous sommes demain. Chloé n'a pas rendu la voiture, et le contrat de David, le numéro 4, est annulé. Nous
> n'avons modifié aucune donnée à la main, seulement l'horloge. Ces boutons sont des outils de
> démonstration : ils n'existent pas dans une utilisation normale.

### 3:00 — Nos limites

**[Clic]** « Nos choix », puis flèche droite. **[Écran 4]** « Ce que notre version ne fait pas encore »

> Soyons clairs sur nos limites. La plus importante : si deux personnes réservent la même voiture au même
> instant, les deux demandes pourraient passer. La solution est connue : verrouiller le véhicule pendant la
> vérification.
>
> On ne peut pas non plus déclarer une voiture réparée, car la demande n'en parlait pas. Enfin, il n'y a pas
> d'authentification, et les données disparaissent à l'arrêt. Ces deux points se traitent à l'entrée et à la
> sortie, pas dans les règles.

### 3:50 — Conclusion

**[Clic]** flèche droite. **[Écran 5]** « Un choix cohérent avec la demande, et un coût assumé »

> Revenons au choix du départ. Nous avons gagné des règles regroupées, que l'on teste seules, et qui ne
> dépendent pas de nos choix techniques. Nous l'avons payé avec plus de classes et des conversions.
>
> Ferions-nous toujours ce choix ? Non. Pour un simple écran de saisie, une architecture en couches suffirait.
> Mais ici, les règles se croisent, dépendent du temps et vont évoluer. C'est pour cela que l'architecture
> hexagonale nous paraît cohérente avec la demande.
>
> Merci de votre attention. Nous sommes prêts à répondre à vos questions.

**À maîtriser :** ADR-013, 018, 019, 020 ; `ContractScheduler`, `DomainConfiguration`.

### Questions probables

- **Comment corriger les réservations simultanées ?** En verrouillant le véhicule pendant la vérification.
  Le besoin s'exprime dans un Port OUT, le verrou se pose dans l'adapter de la base.
- **Les boutons de démo existent-ils en production ?** Non, seulement avec le profil `demo`. Avec un autre
  profil, ces adresses répondent 404.
- **Et pour passer à PostgreSQL ?** Une dépendance et de la configuration, puis relancer les tests. Nous ne
  l'avons pas fait : c'est ce que l'architecture permet, pas un résultat mesuré.
- **Que se passe-t-il si l'application est éteinte la nuit ?** Le passage est manqué, mais les contrats
  concernés sont rattrapés au passage suivant : on compare avec la date du jour, pas avec la veille.
- **Et si on réserve pour aujourd'hui, en pleine journée ?** Le contrat reste en attente jusqu'au passage
  de la nuit. C'est une limite connue : un bouton du vendeur, à la remise des clés, la lèverait.
- **Pourquoi le planificateur est-il une entrée ?** Parce qu'il déclenche l'application. Ce qui compte,
  c'est le sens de l'appel : il appelle le métier, le métier ne l'appelle pas.

---

## Avant de commencer

1. Lancer `LocationAutoApiApplication` dans IntelliJ.
2. Dans `location-auto-front`, lancer `python -m http.server 5500 --bind 127.0.0.1`. Ouvrir `http://localhost:5500` et
   vérifier « API connectée ».
3. Cliquer sur « Agrandir le texte » pour le vidéoprojecteur.
4. Lancer une fois les 10 scénarios : ils doivent tous être « Conforme ».
5. Pour la partie 3, préparer la console d'IntelliJ à côté du navigateur, et la vider.

**Afficher les prénoms :** dans `location-auto-front/js/config.js`, compléter la ligne `presenters`.

**Si l'API ne démarre pas :** continuer sur « Nos choix », qui fonctionne sans elle, et montrer les tests
dans IntelliJ.

**Si un lancement échoue :** ne pas s'acharner. Dire ce qui était attendu, et passer à la suite.

## Si l'on dépasse cinq minutes

| Partie | À couper en premier |
|---|---|
| 1 | Le dernier paragraphe, sur les modules séparés |
| 2 | Le second cas de l'écran 3 : la panne est montrée en direct ensuite |
| 3 | Le choix des adresses, à l'écran 3 : la question sera sans doute posée |
| 4 | Le paragraphe sur le bouton du vendeur |

On coupe du texte, jamais une démonstration.
