package com.liarsdeck;

import com.liarsdeck.controller.ControleurJeu;
import com.liarsdeck.model.cards.Carte;
import com.liarsdeck.model.cards.LotCartes;
import com.liarsdeck.model.cards.Rang;
import com.liarsdeck.model.game.Partie;
import com.liarsdeck.model.observer.EvenementJeu;
import com.liarsdeck.model.persistence.ConfigurationJeu;
import com.liarsdeck.model.persistence.GestionnaireScores;
import com.liarsdeck.model.persistence.JournalFichier;
import com.liarsdeck.model.persistence.Score;
import com.liarsdeck.model.player.Barillet;
import com.liarsdeck.model.player.BotIA;
import com.liarsdeck.model.player.Joueur;
import com.liarsdeck.model.player.JoueurHumain;
import com.liarsdeck.model.strategy.DecisionTour;
import com.liarsdeck.model.strategy.StrategieBluffeuse;
import com.liarsdeck.model.strategy.StrategieCalculatrice;
import com.liarsdeck.model.strategy.StrategieIA;
import com.liarsdeck.model.strategy.StrategiePrudente;
import com.liarsdeck.view.VueConsole;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Tests automatiques sans bibliothèque externe. Code de sortie 1 en cas d'échec. */
public final class TestsLiarsDeck {

    private interface Test {
        void executer() throws Exception;
    }

    private static int echecs = 0;

    public static void main(String[] args) {
        tester("Composite : pile de plis comptée et validée récursivement", TestsLiarsDeck::composite);
        tester("Paquet : 20 cartes dont 8 valides", TestsLiarsDeck::paquet);
        tester("Barillet : mortel seulement sur la chambre chargée", TestsLiarsDeck::barillet);
        tester("Accusation justifiée : le menteur tire", () -> accusation(false));
        tester("Accusation injustifiée : l'accusateur tire", () -> accusation(true));
        tester("Coups illégaux refusés", TestsLiarsDeck::coupsIllegaux);
        tester("Anti-blocage : le dernier avec des cartes doit accuser", TestsLiarsDeck::antiBlocage);
        tester("Mort de l'humain : fin de partie", TestsLiarsDeck::mortHumain);
        tester("Stratégie : le bot devient prudent après 3 clics", TestsLiarsDeck::changementStrategie);
        tester("Stratégies : 2000 parties de bots se terminent", TestsLiarsDeck::simulation);
        tester("Singleton et scores CSV", TestsLiarsDeck::scores);
        tester("Saisies invalides puis partie complète en console", TestsLiarsDeck::console);
        System.out.println(echecs == 0 ? "\nTous les tests passent." : "\n" + echecs + " échec(s).");
        System.exit(echecs == 0 ? 0 : 1);
    }

    private static void composite() {
        LotCartes pile = new LotCartes();
        pile.ajouter(new LotCartes(List.of(new Carte(Rang.ROI), new Carte(Rang.JOKER))));
        pile.ajouter(new LotCartes(List.of(new Carte(Rang.ROI))));
        verifier(pile.compter() == 3, "3 cartes attendues");
        verifier(pile.estValidePour(Rang.ROI), "pile valide pour ROI");
        pile.ajouter(new LotCartes(List.of(new Carte(Rang.AS))));
        verifier(!pile.estValidePour(Rang.ROI), "un as rend la pile invalide");
        verifier(pile.getCartes().size() == 4, "4 cartes à plat");
    }

    private static void paquet() {
        LotCartes paquet = LotCartes.creerPaquet();
        verifier(paquet.compter() == 20, "20 cartes");
        for (Rang cible : Rang.cibles()) {
            verifier(paquet.getCartes().stream().filter(c -> c.estValidePour(cible)).count() == 8,
                    "8 cartes valides pour " + cible);
        }
    }

    private static void barillet() {
        Barillet b = new Barillet(2);
        verifier(!b.tirer() && !b.tirer() && b.tirer(), "PAN attendu au 3e tir");
        refuse(b::tirer);
    }

    private static List<Joueur> joueurs(int nombre, int chambre) {
        List<Joueur> liste = new ArrayList<>();
        for (int i = 0; i < nombre; i++) {
            StrategieIA prudente = new StrategiePrudente(new Random(i));
            liste.add(new BotIA("B" + i, new Barillet(chambre), prudente, prudente));
        }
        return liste;
    }

    /** Cherche une graine où le premier joueur a au moins une carte honnête (ou fausse). */
    private static void accusation(boolean honnete) {
        for (int graine = 0; graine < 100; graine++) {
            Partie partie = new Partie(joueurs(4, 5), new Random(graine));
            List<EvenementJeu> recus = new ArrayList<>();
            partie.ajouterObservateur(recus::add);
            partie.demarrer();
            Rang cible = partie.getInfosTour().cible();
            var choix = partie.getInfosTour().main().stream()
                    .filter(c -> c.estValidePour(cible) == honnete).findFirst();
            if (choix.isEmpty()) {
                continue;
            }
            Joueur auteur = partie.getJoueurCourant();
            partie.jouerCartes(List.of(choix.get()));
            Joueur accusateur = partie.getJoueurCourant();
            partie.accuser();
            Joueur perdant = honnete ? accusateur : auteur;
            Joueur gagnant = honnete ? auteur : accusateur;
            verifier(perdant.getTirs() == 1 && gagnant.getTirs() == 0, "mauvais tireur");
            verifier(partie.getJoueurCourant() == perdant, "le tireur commence la manche suivante");
            verifier(recus.stream().map(e -> e.getClass().getSimpleName()).toList().equals(List.of(
                    "PartieDemarree", "MancheCommencee", "PliPose", "Accusation", "PliRevele",
                    "TirBarillet", "MancheCommencee")), "ordre des événements : " + recus);
            return;
        }
        throw new AssertionError("aucune graine utilisable");
    }

    private static void coupsIllegaux() {
        Partie partie = new Partie(joueurs(4, 5), new Random(1));
        refuse(partie::accuser);
        partie.demarrer();
        refuse(partie::accuser);
        List<Carte> main = partie.getInfosTour().main();
        refuse(() -> partie.jouerCartes(List.of()));
        refuse(() -> partie.jouerCartes(main.subList(0, 4)));
        refuse(() -> partie.jouerCartes(List.of(main.get(0), main.get(0))));
        refuse(() -> partie.jouerCartes(List.of(new Carte(Rang.ROI))));
        verifier(partie.getInfosTour().main().size() == 5, "la main doit rester intacte");
    }

    private static void antiBlocage() {
        Partie partie = new Partie(joueurs(2, 5), new Random(1));
        partie.demarrer();
        Joueur premier = partie.getJoueurCourant();
        partie.jouerCartes(premier.getMain().subList(0, 3));
        partie.jouerCartes(partie.getJoueurCourant().getMain().subList(0, 1));
        verifier(!partie.doitAccuser(), "deux joueurs ont encore des cartes");
        partie.jouerCartes(premier.getMain());
        verifier(premier.getMain().isEmpty() && partie.doitAccuser(), "accusation obligatoire");
        List<Carte> reste = partie.getInfosTour().main();
        refuse(() -> partie.jouerCartes(reste.subList(0, 1)));
        partie.accuser();
        verifier(partie.getInfosTour().main().size() == 5, "nouvelle manche distribuée");
    }

    private static void mortHumain() {
        for (int graine = 0; graine < 500; graine++) {
            List<Joueur> table = joueurs(4, 0);
            Joueur h = new JoueurHumain("H", new Barillet(0));
            table.set(0, h);
            Partie partie = new Partie(table, new Random(graine));
            List<EvenementJeu> recus = new ArrayList<>();
            partie.ajouterObservateur(recus::add);
            partie.demarrer();
            partie.jouerCartes(partie.getInfosTour().main().subList(0, 1));
            partie.accuser();
            if (!h.estVivant()) {
                verifier(partie.estTerminee(), "partie finie");
                verifier(recus.get(recus.size() - 1).equals(
                        new EvenementJeu.PartieTerminee("H", false)), "défaite annoncée");
                refuse(partie::accuser);
                return;
            }
            verifier(!partie.estTerminee(), "la mort d'un bot n'arrête pas la partie");
        }
        throw new AssertionError("l'humain n'est jamais mort");
    }

    private static void changementStrategie() {
        BotIA bot = new BotIA("B", new Barillet(5),
                new StrategieBluffeuse(new Random(1)), new StrategiePrudente(new Random(1)));
        bot.tirerBarillet();
        bot.tirerBarillet();
        verifier(bot.getStrategie() instanceof StrategieBluffeuse, "encore bluffeur après 2 clics");
        bot.tirerBarillet();
        verifier(bot.getStrategie() instanceof StrategiePrudente, "prudent après 3 clics");
    }

    private static void simulation() {
        int[] victoires = new int[3];
        int[] accusationsLibres = new int[3];
        for (int graine = 0; graine < 2000; graine++) {
            Random hasard = new Random(graine);
            List<Joueur> liste = new ArrayList<>();
            List<StrategieIA> strategies = List.of(new StrategiePrudente(hasard),
                    new StrategieBluffeuse(hasard), new StrategieCalculatrice(hasard));
            for (int i = 0; i < 3; i++) {
                liste.add(new BotIA("B" + i, new Barillet(hasard), strategies.get(i), strategies.get(0)));
            }
            Partie partie = new Partie(liste, hasard);
            partie.demarrer();
            int tours = 0;
            while (!partie.estTerminee()) {
                verifier(++tours < 1000, "partie sans fin, graine " + graine);
                BotIA bot = (BotIA) partie.getJoueurCourant();
                DecisionTour decision = bot.choisirAction(partie.getInfosTour());
                if (decision.accusation()) {
                    if (!partie.doitAccuser()) {
                        accusationsLibres[liste.indexOf(bot)]++;
                    }
                    partie.accuser();
                } else {
                    partie.jouerCartes(decision.cartes());
                }
            }
            for (int i = 0; i < 3; i++) {
                victoires[i] += liste.get(i).estVivant() ? 1 : 0;
            }
        }
        System.out.printf("   prudent/bluffeur/calculateur : victoires %d/%d/%d, accusations libres %d/%d/%d%n",
                victoires[0], victoires[1], victoires[2],
                accusationsLibres[0], accusationsLibres[1], accusationsLibres[2]);
        for (int n : accusationsLibres) {
            verifier(n > 0, "chaque stratégie doit parfois accuser d'elle-même");
        }
    }

    private static void scores() throws Exception {
        GestionnaireScores scores = GestionnaireScores.getInstance();
        verifier(scores == GestionnaireScores.getInstance(), "instance unique");
        Path fichier = Files.createTempDirectory("liarsdeck").resolve("data/scores.csv");
        scores.setFichier(fichier);
        verifier(scores.chargerClassement().isEmpty(), "fichier absent = classement vide");
        scores.enregistrerPartie("Ali", false);
        scores.enregistrerPartie("Zoé", true);
        scores.enregistrerPartie("Zoé", false);
        Files.writeString(fichier, Files.readString(fichier) + "ligne,abimée,x\n");
        verifier(scores.chargerClassement().equals(
                List.of(new Score("Zoé", 1, 2), new Score("Ali", 0, 1))), "classement trié");
        refuse(() -> ConfigurationJeu.getInstance().setPseudo("a,b"));
    }

    private static void console() throws Exception {
        Path dossier = Files.createTempDirectory("liarsdeck");
        GestionnaireScores.getInstance().setFichier(dossier.resolve("scores.csv"));
        // Le mélange de saisies valides et invalides finit toujours par terminer la partie.
        String saisie = "abc\n9\n3\nBot-Calcul\n3\nWail\n0\n1\n" + "\n0\n1 1\n1 2 3 4\n99\n1\nm\nx\n".repeat(400);
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        new ControleurJeu(
                new VueConsole(new ByteArrayInputStream(saisie.getBytes(StandardCharsets.UTF_8)),
                        new PrintStream(sortie, true, StandardCharsets.UTF_8)),
                new JournalFichier(dossier.resolve("historique.txt")), new Random(7)).lancer();
        String texte = sortie.toString(StandardCharsets.UTF_8);
        verifier(texte.contains("réservé à un bot"), "pseudo de bot refusé");
        verifier(texte.contains("Rejouer ?"), "la partie doit se terminer");
        List<Score> classement = GestionnaireScores.getInstance().chargerClassement();
        verifier(classement.size() == 1 && classement.get(0).pseudo().equals("Wail"), "score enregistré");
        verifier(Files.readString(dossier.resolve("historique.txt")).contains("FIN Wail"), "journal écrit");
    }

    private static void tester(String nom, Test test) {
        try {
            test.executer();
            System.out.println("[OK]    " + nom);
        } catch (Throwable e) {
            echecs++;
            System.out.println("[ECHEC] " + nom + " : " + e);
        }
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void refuse(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return;
        }
        throw new AssertionError("une erreur était attendue");
    }
}
