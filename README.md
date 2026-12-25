# Liar's Deck (Édition Console Java)

**Mini-Projet — Modèle MVC et Patrons de Conception**

- **Établissement :** Université des Sciences et de la Technologie Houari Boumédiène (USTHB) — Faculté d'Informatique
- **Module :** Principes de conception de logiciels / GL2 (L3 ISIL B, 2026/2027)
- **Enseignants :** R. Aberbour / Mr. Essid
- **Équipe :** 4 étudiants
- **Date limite :** 31/12/2026

> **Pour jouer :** suivre le [tutoriel](#5-tutoriel--lancer-le-jeu-après-avoir-téléchargé-le-zip).
>
> Le code est développé sur la branche `dev`, puis fusionné dans `main`.

---

## 1. Présentation de l'application

**Liar's Deck** (inspiré du mode de cartes de *Liar's Bar*) est un jeu de cartes en console, écrit en Java, fondé sur le bluff, la prise de risque et la déduction. Un joueur humain affronte 3 bots : **Sam**, **Jester** et **Dean**. Le jeu est affiché en anglais.

Le projet illustre :

- l'**architecture MVC** avec séparation stricte des responsabilités ;
- quatre patrons de conception : **Singleton**, **Stratégie**, **Composition (Composite)** et **Observateur** ;
- le **stockage** en mémoire et sur fichier (`.csv` et `.txt`).

La console est l'interface livrée. Le contrôleur ne dépend que de l'interface `VueJeu` : une vue Swing peut donc être ajoutée sans modifier le modèle ni le contrôleur.

---

## 2. Spécification des besoins

### 2.1 Règles du jeu

- **Joueurs :** toujours 1 humain et 3 bots (Sam, Jester et Dean).
- **Paquet de 20 cartes :** 6 rois (*King*), 6 dames (*Queen*), 6 as (*Ace*) et 2 jokers. Le joker est toujours valide.
- **Manche :** une carte cible (roi, dame ou as) est tirée au hasard et chaque joueur vivant reçoit 3 cartes.
- **Tour :** le joueur choisit une action :
  1. poser de 1 à 3 cartes face cachée, censées correspondre à la carte cible (bluff autorisé) ;
  2. accuser (« LIAR! ») l'auteur du **dernier pli**, si c'est un autre joueur ;
  3. lancer un **Devil's Deal**, dès que 4 cartes ont été posées sur la même carte cible.
- **Accusation :** le dernier pli est révélé.
  - Toutes les cartes sont valides : l'accusateur tire sur son propre barillet.
  - Au moins une carte est fausse : l'auteur du pli tire sur son propre barillet.
- **Devil's Deal :** les 4 dernières cartes posées sont révélées. Chaque joueur n'y a droit qu'**une fois par partie**.
  - Un autre joueur a menti : tous les joueurs vivants tirent, sauf celui qui a appelé.
  - Personne d'autre n'a menti : celui qui a appelé tire deux fois de suite.
  - Ses propres mensonges ne comptent pas, sinon il gagnerait à coup sûr. Il commence la manche suivante s'il est vivant.
- **Barillet :** 6 chambres, 1 balle placée au hasard en début de partie, jamais remélangé. Le risque augmente à chaque tir et le sixième est forcément mortel.
- **Nouvelle manche :** le paquet est mélangé et redistribué après chaque tir. Le tireur joue en premier ; s'il est mort, c'est le prochain joueur vivant.
- **Main vide :** un joueur sans cartes ne joue plus pendant la manche, mais son pli reste accusable tant que personne n'a joué après lui.
- **Cartes épuisées :** si toutes les mains sont vides sans accusation, personne ne tire. Le paquet est mélangé, chaque joueur vivant reçoit 3 nouvelles cartes et le joueur suivant commence.
- **Fin de partie :** l'humain est éliminé (défaite) ou il est le seul survivant (victoire). Le jeu propose ensuite de rejouer.

### 2.2 Besoins fonctionnels

| ID | Besoin | Description |
| :--- | :--- | :--- |
| **BF-01** | Menu principal | Nouvelle partie, classement, paramètres (pseudo, délai d'affichage), quitter. |
| **BF-02** | Gestion d'une partie | Distribution, enchaînement des manches et des tours, fin de partie, proposition de rejouer. |
| **BF-03** | Tour de l'humain | Affichage de sa main, choix de 1 à 3 cartes, accusation ou Devil's Deal, saisies invalides refusées sans crash. |
| **BF-04** | Tour des bots | Décision autonome selon la stratégie du bot, sans accès aux cartes cachées. |
| **BF-05** | Affichage des événements | Carte cible, plis, accusations, révélations, tirs (CLICK/BANG), redistribution. |
| **BF-06** | Journal | Enregistrement horodaté des événements dans `data/history.txt`. |
| **BF-07** | Classement | Victoires et parties jouées de chaque pseudo dans `data/scores.csv`. |
| **BF-08** | Devil's Deal | Révélation des 4 dernières cartes et tirs collectifs, ou double tir. |

---

## 3. Conception

### 3.1 Modèle MVC

| Couche | Rôle | Interdit |
| :--- | :--- | :--- |
| **`model/`** | Règles, état du jeu, stratégies, événements, fichiers. `Partie` refuse les coups illégaux. | Afficher, lire le clavier, connaître la vue ou le contrôleur |
| **`view/`** | Affiche, rédige les textes et lit les saisies. | Appliquer les règles du jeu |
| **`controller/`** | Gère le menu, enchaîne les tours, transmet les décisions à `Partie`, enregistre les scores. | Afficher directement |

Déroulement d'un tour :

1. `ControleurJeu` demande à `Partie` le joueur courant et ses `InfosTour`.
2. Il obtient une `DecisionTour` du bot, ou de l'humain par la vue.
3. Il appelle `jouerCartes()`, `accuser()` ou `devilsDeal()` sur `Partie`.
4. `Partie` applique les règles et notifie ses observateurs (`VueConsole`, `JournalFichier`).

### 3.2 Arborescence

```text
tp-GL/
├── run.bat                      compile et lance le jeu
├── test.bat                     compile et lance les tests
├── data/                        créé à l'exécution (scores.csv, history.txt)
├── test/com/liarsdeck/          TestsLiarsDeck
└── src/com/liarsdeck/
    ├── Main.java
    ├── model/
    │   ├── cards/               Rang, ComposantCarte, Carte, LotCartes
    │   ├── player/              Joueur, JoueurHumain, BotIA, Barillet
    │   ├── strategy/            StrategieIA, StrategieBase, StrategiePrudente,
    │   │                        StrategieBluffeuse, StrategieCalculatrice,
    │   │                        InfosTour, DecisionTour
    │   ├── observer/            Observateur, SujetObservable, EvenementJeu
    │   ├── game/                Partie, Table
    │   └── persistence/         GestionnaireScores, Score, ConfigurationJeu, JournalFichier
    ├── view/                    VueJeu, VueConsole, ChoixMenu
    └── controller/              ControleurJeu
```

### 3.3 Les quatre patrons

| Patron | Classes | Pourquoi ici |
| :--- | :--- | :--- |
| **Composite** | `ComposantCarte` (composant), `Carte` (feuille), `LotCartes` (composite) | La pile contient des plis, qui contiennent des cartes. `compter()`, `estValidePour()` et `getCartes()` s'appliquent récursivement à tous les niveaux. |
| **Stratégie** | `StrategieIA`, `StrategiePrudente`, `StrategieBluffeuse`, `StrategieCalculatrice`, `BotIA` (contexte) | Chaque bot a sa personnalité. Après 3 clics survécus, il devient prudent grâce à `setStrategie()`, sans changer de classe. |
| **Observateur** | `SujetObservable`, `Observateur`, `EvenementJeu`, `Partie`, `VueConsole`, `JournalFichier` | `Partie` annonce les événements sans savoir qui l'écoute. Les événements portent des données, jamais du texte. |
| **Singleton** | `GestionnaireScores`, `ConfigurationJeu` | Un seul point d'accès au fichier des scores et aux paramètres. |

> **« Composition » :** l'énoncé est compris comme le patron **Composite**. La composition objet est également présente : un `Joueur` est composé d'un `Barillet` et d'une main (`LotCartes`).

### 3.4 Comportement des bots

Les stratégies reçoivent un objet `InfosTour`, qui contient uniquement ce qu'un vrai joueur verrait. Le contenu du dernier pli n'y figure pas.

| Bot | Stratégie | Pose | Accuse | Devil's Deal |
| :--- | :--- | :--- | :--- | :--- |
| **Sam** | Prudente | Honnête si possible, sinon bluffe avec 1 carte | Si la probabilité que le pli soit honnête est inférieure à 30 % | Si la probabilité que les autres soient honnêtes est inférieure à 40 % |
| **Jester** | Bluffeuse | Bluffe 60 % du temps avec 1 à 3 cartes | 20 % du temps, à l'instinct | 15 % du temps |
| **Dean** | Calculatrice | Honnête si possible, sinon bluffe avec 1 carte | Si cette probabilité est inférieure à 45 % | Si cette probabilité est inférieure à 60 % |

La probabilité est celle que l'auteur ait reçu assez de cartes valides pour remplir son pli (loi hypergéométrique), compte tenu des cartes que le bot connaît.

### 3.5 Diagramme de classes

```mermaid
classDiagram
    direction TB

    namespace Controleur {
        class ControleurJeu {
            -VueJeu vue
            -Observateur journal
            -Random hasard
            +lancer() void
        }
    }

    namespace Vue {
        class VueJeu {
            <<interface>>
            +demanderChoixMenu() ChoixMenu
            +demanderAction(InfosTour) DecisionTour
            +demanderRejouer() boolean
            +demanderPseudo(String) String
            +demanderDelai(int) int
            +afficherClassement(List~Score~) void
            +afficherErreur(String) void
            +setDelai(int) void
        }
        class VueConsole {
            -Scanner clavier
            -PrintStream ecran
            -int delaiMs
            +actualiser(EvenementJeu) void
        }
    }

    namespace Modele_Observateur {
        class Observateur {
            <<interface>>
            +actualiser(EvenementJeu) void
        }
        class SujetObservable {
            <<abstract>>
            -List~Observateur~ observateurs
            +ajouterObservateur(Observateur) void
            +retirerObservateur(Observateur) void
            #notifierObservateurs(EvenementJeu) void
        }
        class EvenementJeu {
            <<interface>>
            PartieDemarree
            MancheCommencee
            PliPose
            Accusation
            PliRevele
            DevilsDealAppele
            DevilsDealRevele
            CartesEpuisees
            TirBarillet
            PartieTerminee
        }
    }

    namespace Modele_Jeu {
        class Partie {
            -List~Joueur~ joueurs
            -Table table
            -int indiceCourant
            -int numeroManche
            +demarrer() void
            +jouerCartes(List~Carte~) void
            +accuser() void
            +devilsDeal() void
            +estTerminee() boolean
            +peutAccuser() boolean
            +peutDevilsDeal() boolean
            +getJoueurCourant() Joueur
            +getInfosTour() InfosTour
        }
        class Table {
            -Rang carteCible
            -LotCartes pile
            -LotCartes dernierPli
            -Joueur auteurDernierPli
            +nouvelleManche(Rang) void
            +poserPli(Joueur, LotCartes) void
            +dernierPliHonnete() boolean
            +dernieresCartes(int) List~Carte~
        }
    }

    namespace Modele_Composite {
        class ComposantCarte {
            <<interface>>
            +compter() int
            +estValidePour(Rang) boolean
            +getCartes() List~Carte~
        }
        class Carte {
            -Rang rang
            +getRang() Rang
        }
        class LotCartes {
            -List~ComposantCarte~ elements
            +creerPaquet()$ LotCartes
            +ajouter(ComposantCarte) void
            +retirer(ComposantCarte) boolean
            +melanger(Random) void
        }
        class Rang {
            <<enumeration>>
            KING
            QUEEN
            ACE
            JOKER
        }
    }

    namespace Modele_Joueurs {
        class Joueur {
            <<abstract>>
            -String nom
            -LotCartes main
            -LotCartes cartesPosees
            -Barillet barillet
            -boolean vivant
            -boolean devilsDealUtilise
            +estHumain()* boolean
            +poser(List~Carte~) LotCartes
            +tirerBarillet() boolean
        }
        class JoueurHumain
        class BotIA {
            -StrategieIA strategie
            -StrategieIA strategieDePeur
            +choisirAction(InfosTour) DecisionTour
            +setStrategie(StrategieIA) void
        }
        class Barillet {
            -int chambreBalle
            -int positionActuelle
            +tirer() boolean
            +getTirs() int
        }
    }

    namespace Modele_Strategie {
        class StrategieIA {
            <<interface>>
            +deciderAction(InfosTour) DecisionTour
        }
        class StrategieBase {
            <<abstract>>
            #veutAccuser(InfosTour)* boolean
            #veutDevilsDeal(InfosTour)* boolean
            #choisirCartes(InfosTour)* List~Carte~
        }
        class StrategiePrudente
        class StrategieBluffeuse
        class StrategieCalculatrice
        class InfosTour {
            <<record>>
        }
        class DecisionTour {
            <<record>>
        }
    }

    namespace Modele_Persistance {
        class GestionnaireScores {
            <<singleton>>
            -GestionnaireScores INSTANCE$
            +getInstance()$ GestionnaireScores
            +enregistrerPartie(String, boolean) void
            +chargerClassement() List~Score~
        }
        class ConfigurationJeu {
            <<singleton>>
            -ConfigurationJeu INSTANCE$
            -String pseudo
            -int delaiMs
            +getInstance()$ ConfigurationJeu
        }
        class JournalFichier {
            -Path fichier
            +actualiser(EvenementJeu) void
        }
    }

    ControleurJeu --> VueJeu
    ControleurJeu ..> Partie
    ControleurJeu --> GestionnaireScores
    ControleurJeu --> ConfigurationJeu
    ControleurJeu --> Observateur

    Observateur <|-- VueJeu
    VueJeu <|.. VueConsole
    Observateur <|.. JournalFichier
    SujetObservable o-- "*" Observateur
    SujetObservable ..> EvenementJeu
    SujetObservable <|-- Partie

    Partie *-- "1" Table
    Partie o-- "2..4" Joueur
    Partie ..> InfosTour
    Table *-- "1" LotCartes

    ComposantCarte <|.. Carte
    ComposantCarte <|.. LotCartes
    LotCartes o-- "*" ComposantCarte
    Carte --> Rang

    Joueur <|-- JoueurHumain
    Joueur <|-- BotIA
    Joueur *-- "1" Barillet
    Joueur *-- "2" LotCartes

    BotIA o-- "2" StrategieIA
    StrategieIA <|.. StrategieBase
    StrategieBase <|-- StrategiePrudente
    StrategieBase <|-- StrategieBluffeuse
    StrategieBase <|-- StrategieCalculatrice
    StrategieIA ..> InfosTour
    StrategieIA ..> DecisionTour
```

---

## 4. Stockage

- **En mémoire :** l'état de la partie (`Partie`, `Table`, `Joueur`) et les paramètres (`ConfigurationJeu`).
- **`data/scores.csv`** (`GestionnaireScores`) : `player,wins,games_played`. Seuls les humains y figurent et les lignes abîmées sont ignorées.
- **`data/history.txt`** (`JournalFichier`) : une ligne horodatée par événement.

---

## 5. Tutoriel : lancer le jeu après avoir téléchargé le ZIP

1. **Installer Java (une seule fois).** Télécharger le **JDK 21** sur [adoptium.net](https://adoptium.net/temurin/releases/?version=21) et garder l'option « Add to PATH » cochée. Pour vérifier, ouvrir un nouveau terminal et taper `javac -version` : il doit afficher 21 ou plus.
2. **Télécharger le projet.** En haut de cette page GitHub, cliquer sur **Code**, puis **Download ZIP**.
3. **Extraire le ZIP.** Clic droit sur le fichier, puis **Extraire tout**. Le jeu ne marche pas si on le lance depuis l'intérieur du ZIP.
4. **Lancer le jeu.** Ouvrir le dossier extrait et double-cliquer sur **`run.bat`**. Si Windows affiche un avertissement, cliquer sur **Informations complémentaires**, puis **Exécuter quand même**.

### Commandes pendant la partie

| Touche | Action |
| :--- | :--- |
| `1` ou `1 3` | Poser la carte 1, ou les cartes 1 et 3 |
| `L` | Accuser le dernier joueur de mentir (LIAR) |
| `D` | Lancer le Devil's Deal (une fois par partie, après 4 cartes posées) |
| `Ctrl+C` | Quitter en pleine partie |

Dans le menu, **3. Settings** permet de choisir son nom et la vitesse d'affichage.

### En cas de problème

| Problème | Solution |
| :--- | :--- |
| `'javac' is not recognized` ou « n'est pas reconnu » | Le JDK n'est pas installé ou pas dans le PATH : refaire l'étape 1, puis rouvrir le dossier. |
| La fenêtre se ferme aussitôt | Ouvrir un terminal dans le dossier et taper `.\run.bat` pour lire l'erreur. |

### Tests, Linux et macOS

`test.bat` lance les tests automatiques sous Windows. Sous Linux ou macOS, dans le dossier du projet :

```bash
javac -encoding UTF-8 -d out -sourcepath src src/com/liarsdeck/Main.java
java -Dstdout.encoding=UTF-8 -cp out com.liarsdeck.Main
```

---

## 6. Livrables

1. Application Java fonctionnelle, avec Javadoc et tests
2. Rapport de projet :
   - présentation de l'application
   - spécification des besoins fonctionnels
   - diagramme de classes (MVC et patrons)
   - code source documenté
3. Bonus éventuel : interface Swing
