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

    /** Crée une vue qui lit et écrit sur les flux donnés. */
    public VueConsole(InputStream entree, PrintStream sortie) {
        this.clavier = new Scanner(entree, StandardCharsets.UTF_8);
        this.ecran = sortie;
    }

    @Override
    public ChoixMenu demanderChoixMenu() {
        ecran.println();
        ecran.println("=== LIAR'S DECK ===");
        ecran.println("1. New game");
        ecran.println("2. Leaderboard");
        ecran.println("3. Settings");
        ecran.println("4. Quit");
        while (true) {
            switch (lire("Your choice: ")) {
                case "1": return ChoixMenu.NOUVELLE_PARTIE;
                case "2": return ChoixMenu.CLASSEMENT;
                case "3": return ChoixMenu.PARAMETRES;
                case "4": return ChoixMenu.QUITTER;
                default: afficherErreur("Type a number from 1 to 4.");
            }
        }
    }

    @Override
    public DecisionTour demanderAction(InfosTour infos) {
        afficherTable(infos);
        while (true) {
            String saisie = lire(invite(infos));
            if (saisie.equalsIgnoreCase("l")) {
                if (infos.peutAccuser()) {
                    return DecisionTour.accuser();
                }
                afficherErreur("There is no play to call right now.");
            } else if (saisie.equalsIgnoreCase("d")) {
                if (infos.peutDevilsDeal()) {
                    return DecisionTour.devilsDeal();
                }
                afficherErreur("Devil's Deal: once per game, after 4 cards on this target card.");
            } else {
                List<Carte> cartes = lireCartes(saisie, infos.main());
                if (cartes != null) {
                    return DecisionTour.poser(cartes);
                }
                afficherErreur("Type 1 to 3 different numbers from your hand, e.g. 1 3");
            }
        }
    }

    private static String invite(InfosTour infos) {
        return "Card numbers to play"
                + (infos.peutAccuser() ? ", L to call LIAR" : "")
                + (infos.peutDevilsDeal() ? ", D for DEVIL'S DEAL" : "") + ": ";
    }

    private void afficherTable(InfosTour infos) {
        ecran.println();
        ecran.println("--- YOUR TURN --- Target card: " + nom(infos.cible()));
        for (InfosTour.EtatJoueur j : infos.joueurs()) {
            ecran.printf("  %-15s %s%n", j.nom(), j.vivant()
                    ? j.nbCartes() + " card(s), " + j.tirs() + "/" + Barillet.NB_CHAMBRES + " shots"
                    : "eliminated");
        }
        StringBuilder main = new StringBuilder("Your hand:");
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
            String saisie = lire("Play again? (y/n): ").toLowerCase();
            if (saisie.equals("y") || saisie.equals("n")) {
                return saisie.equals("y");
            }
            afficherErreur("Type y or n.");
        }
    }

    @Override
    public String demanderPseudo(String actuel) {
        String saisie = lire("Name [" + actuel + "]: ");
        return saisie.isEmpty() ? actuel : saisie;
    }

    @Override
    public int demanderDelai(int actuel) {
        while (true) {
            String saisie = lire("Display delay in ms [" + actuel + "]: ");
            if (saisie.isEmpty()) {
                return actuel;
            }
            if (saisie.matches("\\d{1,6}")) {
                return Integer.parseInt(saisie);
            }
            afficherErreur("Type a whole number.");
        }
    }

    @Override
    public void afficherClassement(List<Score> scores) {
        ecran.println();
        ecran.println("=== LEADERBOARD ===");
        if (scores.isEmpty()) {
            ecran.println("No game recorded yet.");
        }
        int place = 1;
        for (Score s : scores) {
            ecran.printf("%2d. %-15s %d win(s) / %d game(s)%n",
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
                    "\nThe game begins: " + String.join(", ", e.joueurs()) + ".";
            case EvenementJeu.MancheCommencee e ->
                    "\n##### ROUND " + e.numero() + " ##### Target card: " + nom(e.cible())
                            + " (" + e.premierJoueur() + " starts)";
            case EvenementJeu.PliPose e ->
                    "> " + e.joueur() + " plays " + e.nbCartes() + " card(s), "
                            + e.cartesRestantes() + " left.";
            case EvenementJeu.Accusation e ->
                    "\n" + e.accusateur() + " calls " + e.accuse() + " a LIAR!";
            case EvenementJeu.PliRevele e ->
                    e.auteur() + " played: "
                            + e.cartes().stream().map(VueConsole::nom).collect(Collectors.joining(", "))
                            + (e.honnete() ? " -> it was the truth!" : " -> it was a lie!");
            case EvenementJeu.DevilsDealAppele e ->
                    "\n" + e.joueur() + " calls a DEVIL'S DEAL! Revealing the last 4 cards...";
            case EvenementJeu.DevilsDealRevele e ->
                    e.cartes().stream().map(c -> "  " + c.auteur() + ": " + nom(c.rang())
                            + (c.valide() ? " (true)" : " (lie)")).collect(Collectors.joining("\n"))
                            + (e.mensonge()
                            ? "\nSomeone else lied! Everyone except " + e.joueur() + " must shoot."
                            : "\nNobody else lied! " + e.joueur() + " must shoot twice.");
            case EvenementJeu.CartesEpuisees e ->
                    "\nAll cards have been played. Shuffling the deck and dealing again.";
            case EvenementJeu.TirBarillet e ->
                    e.joueur() + " pulls the trigger (shot #" + e.numeroTir() + ")... "
                            + (e.mortel() ? "BANG! Eliminated." : "CLICK. Still alive.");
            case EvenementJeu.PartieTerminee e -> e.victoire()
                    ? "\n*** " + e.joueur() + " wins the game! ***"
                    : "\n*** " + e.joueur() + ", you are eliminated. Game over. ***";
        };
    }

    private static String nom(Rang rang) {
        return switch (rang) {
            case KING -> "King";
            case QUEEN -> "Queen";
            case ACE -> "Ace";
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
