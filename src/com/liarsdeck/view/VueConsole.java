package com.liarsdeck.view;

import com.liarsdeck.model.cards.Carte;
import com.liarsdeck.model.cards.Rang;
import com.liarsdeck.model.observer.EvenementJeu;
import com.liarsdeck.model.persistence.Score;
import com.liarsdeck.model.player.Barillet;
import com.liarsdeck.model.strategy.DecisionTour;
import com.liarsdeck.model.strategy.InfosTour;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Vue en mode texte : seule classe qui écrit à l'écran et lit le clavier. */
public class VueConsole implements VueJeu {

    private final Scanner clavier;
    private final PrintStream ecran;
    private int delaiMs;

    public VueConsole(InputStream entree, PrintStream sortie) {
        this.clavier = new Scanner(entree, StandardCharsets.UTF_8);
        this.ecran = sortie;
    }

    @Override
    public ChoixMenu demanderChoixMenu() {
        ecran.println();
        ecran.println("=== LIAR'S DECK ===");
        ecran.println("1. Nouvelle partie");
        ecran.println("2. Classement");
        ecran.println("3. Paramètres");
        ecran.println("4. Quitter");
        while (true) {
            switch (lire("Votre choix : ")) {
                case "1": return ChoixMenu.NOUVELLE_PARTIE;
                case "2": return ChoixMenu.CLASSEMENT;
                case "3": return ChoixMenu.PARAMETRES;
                case "4": return ChoixMenu.QUITTER;
                default: afficherErreur("Tapez un chiffre de 1 à 4.");
            }
        }
    }

    @Override
    public DecisionTour demanderAction(InfosTour infos) {
        afficherTable(infos);
        while (true) {
            String saisie = lire(invite(infos));
            if (saisie.equalsIgnoreCase("m")) {
                if (infos.peutAccuser()) {
                    return DecisionTour.accuser();
                }
                afficherErreur("Aucun pli à accuser pour le moment.");
            } else if (infos.accusationObligatoire()) {
                afficherErreur("Vous êtes le dernier à avoir des cartes : tapez M.");
            } else {
                List<Carte> cartes = lireCartes(saisie, infos.main());
                if (cartes != null) {
                    return DecisionTour.poser(cartes);
                }
                afficherErreur("Tapez de 1 à 3 numéros différents de votre main, ex. : 1 3");
            }
        }
    }

    private static String invite(InfosTour infos) {
        if (infos.accusationObligatoire()) {
            return "Accusation obligatoire, tapez M : ";
        }
        return infos.peutAccuser()
                ? "Numéros des cartes à poser, ou M pour « MENTEUR ! » : "
                : "Numéros des cartes à poser : ";
    }

    private void afficherTable(InfosTour infos) {
        ecran.println();
        ecran.println("--- À VOUS DE JOUER --- Carte cible : " + nom(infos.cible()));
        for (InfosTour.EtatJoueur j : infos.joueurs()) {
            ecran.printf("  %-15s %s%n", j.nom(), j.vivant()
                    ? j.nbCartes() + " carte(s), " + j.tirs() + "/" + Barillet.NB_CHAMBRES + " tirs"
                    : "éliminé");
        }
        StringBuilder main = new StringBuilder("Votre main :");
        for (int i = 0; i < infos.main().size(); i++) {
            main.append("  [").append(i + 1).append("] ").append(nom(infos.main().get(i).getRang()));
        }
        ecran.println(main);
    }

    /** @return les cartes choisies, ou null si la saisie est invalide */
    private static List<Carte> lireCartes(String saisie, List<Carte> main) {
        List<Carte> choisies = new ArrayList<>();
        for (String morceau : saisie.split("[\\s,]+")) {
            if (!morceau.matches("[1-9]") || Integer.parseInt(morceau) > main.size()) {
                return null;
            }
            Carte carte = main.get(Integer.parseInt(morceau) - 1);
            if (choisies.contains(carte)) {
                return null;
            }
            choisies.add(carte);
        }
        return choisies.size() <= 3 ? choisies : null;
    }

    @Override
    public boolean demanderRejouer() {
        while (true) {
            String saisie = lire("Rejouer ? (o/n) : ").toLowerCase();
            if (saisie.equals("o") || saisie.equals("n")) {
                return saisie.equals("o");
            }
            afficherErreur("Tapez o ou n.");
        }
    }

    @Override
    public String demanderPseudo(String actuel) {
        String saisie = lire("Pseudo [" + actuel + "] : ");
        return saisie.isEmpty() ? actuel : saisie;
    }

    @Override
    public int demanderDelai(int actuel) {
        while (true) {
            String saisie = lire("Délai d'affichage en ms [" + actuel + "] : ");
            if (saisie.isEmpty()) {
                return actuel;
            }
            if (saisie.matches("\\d{1,6}")) {
                return Integer.parseInt(saisie);
            }
            afficherErreur("Tapez un nombre entier.");
        }
    }

    @Override
    public void afficherClassement(List<Score> scores) {
        ecran.println();
        ecran.println("=== CLASSEMENT ===");
        if (scores.isEmpty()) {
            ecran.println("Aucune partie enregistrée.");
        }
        int place = 1;
        for (Score s : scores) {
            ecran.printf("%2d. %-15s %d victoire(s) / %d partie(s)%n",
                    place++, s.pseudo(), s.victoires(), s.partiesJouees());
        }
    }

    @Override
    public void afficherErreur(String message) {
        ecran.println("! " + message);
    }

    @Override
    public void setDelai(int millisecondes) {
        delaiMs = millisecondes;
    }

    @Override
    public void actualiser(EvenementJeu evenement) {
        ecran.println(decrire(evenement));
        pause();
    }

    private static String decrire(EvenementJeu evenement) {
        return switch (evenement) {
            case EvenementJeu.PartieDemarree e ->
                    "\nLa partie commence : " + String.join(", ", e.joueurs()) + ".";
            case EvenementJeu.MancheCommencee e ->
                    "\n##### MANCHE " + e.numero() + " ##### Carte cible : " + nom(e.cible())
                            + " (" + e.premierJoueur() + " commence)";
            case EvenementJeu.PliPose e ->
                    "> " + e.joueur() + " pose " + e.nbCartes() + " carte(s), il lui en reste "
                            + e.cartesRestantes() + ".";
            case EvenementJeu.Accusation e ->
                    "\n" + e.accusateur() + (e.obligatoire() ? " est obligé d'accuser " : " accuse ")
                            + e.accuse() + " : « MENTEUR ! »";
            case EvenementJeu.PliRevele e ->
                    "Cartes de " + e.auteur() + " : "
                            + e.cartes().stream().map(VueConsole::nom).collect(Collectors.joining(", "))
                            + (e.honnete() ? " -> c'était la vérité !" : " -> c'était un mensonge !");
            case EvenementJeu.TirBarillet e ->
                    e.joueur() + " presse la détente (tir n°" + e.numeroTir() + ")... "
                            + (e.mortel() ? "PAN ! Éliminé." : "CLIC. Survivant.");
            case EvenementJeu.PartieTerminee e -> e.victoire()
                    ? "\n*** " + e.joueur() + " remporte la partie ! ***"
                    : "\n*** " + e.joueur() + ", vous êtes éliminé. Partie perdue. ***";
        };
    }

    private static String nom(Rang rang) {
        return switch (rang) {
            case ROI -> "Roi";
            case DAME -> "Dame";
            case AS -> "As";
            case JOKER -> "Joker";
        };
    }

    private String lire(String invite) {
        ecran.print(invite);
        ecran.flush();
        return clavier.nextLine().trim();
    }

    private void pause() {
        try {
            Thread.sleep(delaiMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
