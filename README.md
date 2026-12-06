# Liar's Deck (Édition Console Java)

**Mini-Projet — Modèle MVC et Patrons de Conception**

- **Établissement :** Université des Sciences et de la Technologie Houari Boumédiène (USTHB) — Faculté d'Informatique
- **Module :** Principes de conception de logiciels / GL2 (L3 ISIL B, 2026/2027)
- **Enseignants :** R. Aberbour / Mr. Essid
- **Équipe :** 4 étudiants
- **Date limite :** 31/12/2026

---

## 1. Présentation de l'application

**Liar's Deck** (inspiré du mode de cartes de *Liar's Bar*) est un jeu de cartes stratégique en mode console développé en Java, reposant sur le bluff, la prise de risque et la déduction.

L'application est conçue pour illustrer rigoureusement :

- l'**architecture MVC (Modèle – Vue – Contrôleur)** avec séparation stricte des responsabilités ;
- la mise en œuvre cohérente de **quatre patrons de conception** : **Singleton**, **Stratégie**, **Composition (Composite)** et **Observateur** ;
- la **persistance des données** en mémoire et sur fichier (`.csv` et `.txt`).

---

## 2. Spécification des besoins fonctionnels & Règles du jeu

### 2.1 Règles de Liar's Deck (version console)

- **Joueurs :** 4 joueurs par défaut (1 joueur humain + 3 bots IA aux comportements distincts).
- **Paquet de 20 cartes :**
  - `6 × ROI`
  - `6 × DAME`
  - `6 × AS`
  - `2 × JOKER` (le Joker est un atout : il compte toujours comme valide quelle que soit la carte cible).
- **Déroulement d'une manche :**
  - Une carte cible (`ROI`, `DAME` ou `AS`) est tirée aléatoirement pour la manche.
  - Chaque joueur encore en vie reçoit 5 cartes.
  - À son tour, un joueur choisit l'une des deux actions suivantes :
    1. Poser de **1 à 3 cartes** face cachée en déclarant qu'elles correspondent à la carte cible (bluff autorisé).
    2. **Accuser « MENTEUR ! »** sur le dernier pli posé (action disponible uniquement si au moins un pli a déjà été joué dans la manche).
- **Résolution d'une accusation (« MENTEUR ! ») :**
  - Les cartes du dernier pli sont révélées.
  - Si **toutes** les cartes sont valides (correspondent à la carte cible ou sont des `JOKER`), l'accusateur a tort et doit tirer sur son propre barillet.
  - Si **au moins une** carte est fausse, le joueur ayant posé le pli est démasqué et doit tirer sur son propre barillet.
- **Mécanique du barillet (roulette à 6 chambres) :**
  - Chaque joueur possède un `Barillet` de 6 chambres contenant 1 balle placée à une position aléatoire en début de partie.
  - À chaque tir :
    - **CLIC :** chambre vide → le joueur survit et la chambre avance d'un cran ; une nouvelle manche commence.
    - **PAN :** la balle est tirée → le joueur est éliminé de la partie ; une nouvelle manche commence avec les survivants.
- **Règle de fin de main / anti-blocage :**
  - Un joueur qui vide sa main reste en sécurité hors de la manche courante sans risquer de tirer tant que la manche continue.
  - Si un seul joueur possède encore des cartes en main (tous les autres survivants ont posé leur dernière carte), ce dernier joueur est **contraint d'accuser « MENTEUR ! »** sur le dernier pli joué afin d'éviter tout blocage de la manche.
- **Condition de victoire :** le dernier joueur en vie remporte la partie.

### 2.2 Besoins fonctionnels principaux

| ID | Besoin fonctionnel | Description |
| :--- | :--- | :--- |
| **BF-01** | Menu principal console | Lancer une nouvelle partie, consulter le classement, régler les paramètres (ex. nombre de bots/délai d'affichage) ou quitter. |
| **BF-02** | Gestion d'une partie | Initialisation des joueurs, du paquet de 20 cartes, des barillets et enchaînement des manches jusqu'à un seul survivant. |
| **BF-03** | Tour du joueur humain | Affichage privé de sa main, sélection de 1 à 3 cartes ou accusation « MENTEUR ! », avec validation stricte des entrées clavier. |
| **BF-04** | Tour des bots IA | Prise de décision autonome (poser honnêtement, bluffer ou accuser) selon la stratégie assignée au bot. |
| **BF-05** | Notification temps réel | Affichage console clair des événements de jeu (carte cible, nombre de cartes posées, accusations, révélation des cartes, CLIC/PAN). |
| **BF-06** | Journalisation de partie | Enregistrement automatique des événements importants dans `data/historique.txt`. |
| **BF-07** | Classement persistant | Sauvegarde et chargement du palmarès des victoires dans `data/scores.csv`. |

---

## 3. Architecture MVC et Patrons de Conception

### 3.1 Règle d'or du modèle MVC

- **`model/` (Modèle) :** contient exclusivement la logique métier, l'état du jeu, les cartes, les stratégies IA, les singletons de persistance/configuration et les abstractions d'observation. Aucun `System.out` ni `Scanner` ne doit apparaître dans `model/`.
- **`view/` (Vue) :** implémente `Observateur`. Reçoit des objets `EvenementJeu` émis par le modèle pour afficher l'état du jeu en console (`VueConsole`) ou écrire les logs (`JournalFichier`).
- **`controller/` (Contrôleur) :** lit les choix du joueur humain en console, valide le format d'entrée, orchestre le démarrage de la partie et transmet les commandes au Modèle (`Partie`).

### 3.2 Arborescence prévue du projet

```text
tp-GL/
├── README.md
├── data/
│   ├── scores.csv                       # Classement persistant (généré à l'exécution)
│   └── historique.txt                   # Journal détaillé des parties (généré à l'exécution)
└── src/
    └── com/
        └── liarsdeck/
            ├── Main.java                # Point d'entrée (assemble Modèle, Vues et Contrôleur)
            ├── model/
            │   ├── cards/
            │   │   ├── Rang.java                # Enum : ROI, DAME, AS, JOKER
            │   │   ├── ComposantCarte.java      # Interface Component (Patron Composition)
            │   │   ├── Carte.java               # Feuille (Leaf)
            │   │   └── LotCartes.java           # Composite (main, deck, pli posé)
            │   ├── strategy/
            │   │   ├── StrategieIA.java         # Interface Strategy
            │   │   ├── DecisionTour.java        # Résultat structuré d'une décision IA
            │   │   ├── StrategiePrudente.java   # Joue honnêtement, accuse peu
            │   │   ├── StrategieBluffeuse.java  # Bluffe fréquemment
            │   │   └── StrategieCalculatrice.java # Évalue les probabilités selon les cartes restantes
            │   ├── observer/
            │   │   ├── Observateur.java         # Interface Observer personnalisée
            │   │   ├── SujetObservable.java     # Classe abstraite Subject
            │   │   └── EvenementJeu.java        # Événement typé envoyé aux observateurs
            │   ├── persistence/
            │   │   ├── GestionnaireScores.java  # Singleton : lecture/écriture de scores.csv
            │   │   └── ConfigurationJeu.java    # Singleton : paramètres globaux du jeu
            │   ├── player/
            │   │   ├── Barillet.java            # Roulette 6 chambres, 1 balle
            │   │   ├── Joueur.java              # Classe abstraite (compose Barillet + LotCartes)
            │   │   ├── JoueurHumain.java        # Représentation du joueur humain
            │   │   └── BotIA.java               # Joueur contrôlé par une StrategieIA
            │   └── game/
            │       ├── Table.java               # État d'une manche (carte cible, pli précédent)
            │       └── Partie.java              # Hérite de SujetObservable ; moteur principal
            ├── view/
            │   ├── VueConsole.java              # Implémente Observateur (affichage terminal)
            │   └── JournalFichier.java          # Implémente Observateur (écriture historique.txt)
            └── controller/
                └── ControleurJeu.java           # Boucle menu + saisie utilisateur + appels au Modèle
```

### 3.3 Intégration des 4 Patrons de Conception

| Patron | Classes concernées | Rôle dans Liar's Deck |
| :--- | :--- | :--- |
| **Singleton** | `GestionnaireScores`, `ConfigurationJeu` | Garantir une instance unique et centralisée pour la gestion du fichier `scores.csv` (évite les conflits d'écriture) et les paramètres globaux de la partie. |
| **Stratégie** | `StrategieIA`, `StrategiePrudente`, `StrategieBluffeuse`, `StrategieCalculatrice`, `BotIA` | Permettre aux bots IA d'adopter des personnalités différentes et interchangeables dynamiquement (`setStrategie(...)`) sans modifier la classe `BotIA`. |
| **Composition (Composite)** | `ComposantCarte`, `Carte`, `LotCartes` | Traiter uniformément une carte individuelle (`Carte`) et un ensemble de cartes (`LotCartes` : paquet, main ou pli) via les méthodes `estValidePour(Rang)`, `compter()` et `afficher()`. *(Note : l'agrégation/composition objet classique est également présente via `Joueur` qui possède un `Barillet` et un `LotCartes`.)* |
| **Observateur** | `SujetObservable`, `Observateur`, `EvenementJeu`, `Partie`, `VueConsole`, `JournalFichier` | Découpler le moteur `Partie` de ses sorties. Plusieurs observateurs indépendants (`VueConsole` et `JournalFichier`) réagissent automatiquement aux événements de jeu sans dépendance du modèle vers l'UI. |

> **Note pédagogique (Patron Composition) :** le cahier des charges mentionne « Composition » parmi les patrons GoF. L'implémentation adopte le patron **Composite** (`ComposantCarte` / `Carte` / `LotCartes`) tout en respectant la **composition objet** (`Joueur` composé d'un `Barillet` et d'un `LotCartes`), couvrant ainsi les deux interprétations possibles lors de l'évaluation. *(À confirmer si besoin auprès de R. Aberbour / Mr. Essid.)*

### 3.4 Diagramme de classes UML (MVC + Patrons)

```mermaid
classDiagram
    %% ===== ARCHITECTURE MVC =====
    class ControleurJeu {
        -Partie partie
        -VueConsole vue
        +lancer() void
        +demarrerNouvellePartie() void
        +gererTourHumain() void
    }

    class VueConsole {
        +actualiser(EvenementJeu evt) void
        +afficherMenu() void
        +demanderAction() int
    }

    class JournalFichier {
        -String cheminFichier
        +actualiser(EvenementJeu evt) void
    }

    %% ===== PATRON OBSERVATEUR =====
    class Observateur {
        <<interface>>
        +actualiser(EvenementJeu evt) void
    }

    class SujetObservable {
        <<abstract>>
        -List~Observateur~ observateurs
        +ajouterObservateur(Observateur o) void
        +retirerObservateur(Observateur o) void
        #notifierObservateurs(EvenementJeu evt) void
    }

    class EvenementJeu {
        -String type
        -String message
    }

    SujetObservable o-- "*" Observateur
    Observateur <|.. VueConsole
    Observateur <|.. JournalFichier
    Observateur ..> EvenementJeu

    %% ===== MODELE : JEU & TABLE =====
    class Partie {
        -Table table
        -List~Joueur~ joueurs
        +demarrer() void
        +jouerCartes(Joueur j, LotCartes pli) void
        +accuserMenteur(Joueur accusateur) void
    }

    class Table {
        -Rang carteCible
        -LotCartes dernierPli
        -Joueur dernierJoueur
        +nouvelleManche() void
        +verifierDernierPli() boolean
    }

    SujetObservable <|-- Partie
    Partie *-- "1" Table
    Partie *-- "4" Joueur
    ControleurJeu --> Partie
    ControleurJeu --> VueConsole

    %% ===== PATRON COMPOSITION (COMPOSITE) =====
    class ComposantCarte {
        <<interface>>
        +estValidePour(Rang cible) boolean
        +compter() int
        +afficher() String
    }

    class Carte {
        -Rang rang
        +estValidePour(Rang cible) boolean
        +compter() int
        +afficher() String
    }

    class LotCartes {
        -List~ComposantCarte~ elements
        +ajouter(ComposantCarte c) void
        +melanger() void
        +estValidePour(Rang cible) boolean
        +compter() int
        +afficher() String
    }

    ComposantCarte <|.. Carte
    ComposantCarte <|.. LotCartes
    LotCartes o-- "*" ComposantCarte

    %% ===== JOUEURS & BARILLET =====
    class Joueur {
        <<abstract>>
        #String nom
        #boolean vivant
        #LotCartes main
        #Barillet barillet
        +estVivant() boolean
        +tirerBarillet() boolean
    }

    class JoueurHumain
    class BotIA {
        -StrategieIA strategie
        +choisirAction(Table t) DecisionTour
        +setStrategie(StrategieIA s) void
    }

    class Barillet {
        -int chambreBalle
        -int positionActuelle
        +tirer() boolean
    }

    Joueur <|-- JoueurHumain
    Joueur <|-- BotIA
    Joueur *-- "1" Barillet
    Joueur *-- "1" LotCartes

    %% ===== PATRON STRATEGIE =====
    class StrategieIA {
        <<interface>>
        +deciderAction(BotIA bot, Table table) DecisionTour
    }

    class StrategiePrudente {
        +deciderAction(BotIA bot, Table table) DecisionTour
    }
    class StrategieBluffeuse {
        +deciderAction(BotIA bot, Table table) DecisionTour
    }
    class StrategieCalculatrice {
        +deciderAction(BotIA bot, Table table) DecisionTour
    }

    StrategieIA <|.. StrategiePrudente
    StrategieIA <|.. StrategieBluffeuse
    StrategieIA <|.. StrategieCalculatrice
    BotIA o-- "1" StrategieIA

    %% ===== PATRON SINGLETON =====
    class GestionnaireScores {
        -GestionnaireScores instance$
        -GestionnaireScores()
        +getInstance()$ GestionnaireScores
        +enregistrerVictoire(String nomJoueur) void
        +chargerClassement() List~String~
    }

    class ConfigurationJeu {
        -ConfigurationJeu instance$
        -int nbJoueurs
        -ConfigurationJeu()
        +getInstance()$ ConfigurationJeu
    }

    Partie ..> GestionnaireScores
    Partie ..> ConfigurationJeu
```

---

## 4. Stockage et Persistance

- **En mémoire :** pendant la partie, `Partie`, `Table`, `LotCartes` et `Barillet` maintiennent l'état courant des manches, mains et éliminations.
- **Sur fichier :**
  - `data/scores.csv` (géré par le Singleton `GestionnaireScores`) : stocke les statistiques/victoires des joueurs (format ex. `nom,victoires,parties_jouees`) et alimente le classement au menu principal.
  - `data/historique.txt` (géré par l'observateur `JournalFichier`) : conserve une trace horodatée de chaque manche, accusation et tir de barillet.

---

## 5. Répartition du travail (Équipe de 4)

### 5.1 Distribution des rôles

| Membre | Responsabilité principale | Packages / Fichiers attribués |
| :--- | :--- | :--- |
| **Membre 1 — Noyau Cartes, Joueurs & Barillet** | Patron Composite, entités `Joueur`, mécanique de roulette `Barillet`. | `model/cards/**`, `model/player/Barillet.java`, `Joueur.java`, `JoueurHumain.java` |
| **Membre 2 — Moteur de Jeu & Observateur** | Patron Observateur, règles de `Table` et `Partie` (distribution, tours, anti-blocage, victoire). | `model/observer/**`, `model/game/**` |
| **Membre 3 — IA & Persistance (Singletons)** | Patrons Stratégie (3 personnalités IA) et Singleton (`GestionnaireScores`, `ConfigurationJeu`). | `model/strategy/**`, `model/player/BotIA.java`, `model/persistence/**` |
| **Membre 4 — Vue Console, Logs & Contrôleur** | Architecture MVC côté UI/Contrôleur : affichage terminal, écriture de `historique.txt`, saisies sécurisées. | `view/**`, `controller/**`, `Main.java` |

### 5.2 Planning sur 4 semaines (Échéance : 31/12/2026)

- **Semaine 1 (01/12 – 07/12) — Conception & Contrats :**
  - Finaliser les interfaces partagées (`ComposantCarte`, `StrategieIA`, `Observateur`, `SujetObservable`, `EvenementJeu`).
  - Initialiser le dépôt Git et figer le diagramme de classes UML.
- **Semaine 2 (08/12 – 14/12) — Développement en parallèle :**
  - Chaque membre implémente ses classes et teste unitairement ses composants.
- **Semaine 3 (15/12 – 21/12) — Intégration MVC & Tests :**
  - Assemblage complet dans `Main.java`, tests des cas limites (`Joker`, main vide, règle anti-blocage à 1 joueur, persistance `scores.csv` / `historique.txt`).
- **Semaine 4 (22/12 – 30/12) — Documentation & Rapport :**
  - Rédaction de la Javadoc sur toutes les classes/méthodes publiques.
  - Finalisation du rapport (1. Présentation, 2. Besoins fonctionnels, 3. Diagramme de classes UML, 4. Code source documenté).
  - Livraison au plus tard le **31/12/2026**.

---

## 6. Compilation et Exécution (Java Console)

Une fois les fichiers sources créés sous `src/`, compiler et exécuter depuis la racine du projet (`tp-GL/`) :

```bash
# Création du dossier de sortie et compilation
mkdir -p out data
javac -d out $(find src -name "*.java")

# Lancement du jeu
java -cp out com.liarsdeck.Main
```

---

## 7. Checklist des livrables attendus

- [ ] Application fonctionnelle en Java (mode console, sans crash sur saisie invalide).
- [ ] Respect strict du modèle MVC (aucun affichage dans `model/`).
- [ ] Mise en œuvre vérifiable des 4 patrons : **Singleton**, **Stratégie**, **Composition (Composite)**, **Observateur**.
- [ ] Persistance fonctionnelle sur fichiers (`data/scores.csv`, `data/historique.txt`).
- [ ] Rapport de projet complet :
  - Présentation de l'application
  - Spécification des besoins fonctionnels
  - Diagramme de classes illustrant le modèle MVC et les 4 patrons de conception
  - Code source documenté (Javadoc + commentaires pertinents)
