package com.liarsdeck.controller;

import com.liarsdeck.model.game.Partie;
import com.liarsdeck.model.observer.Observateur;
import com.liarsdeck.model.persistence.ConfigurationJeu;
import com.liarsdeck.model.persistence.GestionnaireScores;
import com.liarsdeck.model.player.Barillet;
import com.liarsdeck.model.player.BotIA;
import com.liarsdeck.model.player.Joueur;
import com.liarsdeck.model.player.JoueurHumain;
import com.liarsdeck.model.strategy.DecisionTour;
import com.liarsdeck.model.strategy.InfosTour;
import com.liarsdeck.model.strategy.StrategieBluffeuse;
import com.liarsdeck.model.strategy.StrategieCalculatrice;
import com.liarsdeck.model.strategy.StrategieIA;
import com.liarsdeck.model.strategy.StrategiePrudente;
import com.liarsdeck.view.VueJeu;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

/** Contrôleur : gère le menu, enchaîne les tours et transmet les décisions au modèle. */
public class ControleurJeu {

    /** Sam est prudent, Jester bluffe, Dean calcule. */
    private static final List<String> NOMS_BOTS = List.of("Sam", "Jester", "Dean");

    private final VueJeu vue;
    private final Observateur journal;
    private final Random hasard;
    private final ConfigurationJeu configuration = ConfigurationJeu.getInstance();
    private final GestionnaireScores scores = GestionnaireScores.getInstance();

    /** Relie la vue, le journal et la source de hasard. */
    public ControleurJeu(VueJeu vue, Observateur journal, Random hasard) {
        this.vue = vue;
        this.journal = journal;
        this.hasard = hasard;
    }

    /** Affiche le menu jusqu'à ce que l'utilisateur quitte ou ferme l'entrée clavier. */
    public void lancer() {
        try {
            boolean continuer = true;
            while (continuer) {
                switch (vue.demanderChoixMenu()) {
                    case NOUVELLE_PARTIE -> jouerParties();
                    case CLASSEMENT -> montrerClassement();
                    case PARAMETRES -> reglerParametres();
                    case QUITTER -> continuer = false;
                }
            }
        } catch (NoSuchElementException e) {
            // Entrée clavier fermée (Ctrl+Z ou Ctrl+D) : on quitte proprement.
        }
    }

    private void jouerParties() {
        do {
            jouerUnePartie();
        } while (vue.demanderRejouer());
    }

    private void jouerUnePartie() {
        Joueur humain = new JoueurHumain(configuration.getPseudo(), new Barillet(hasard));
        Partie partie = new Partie(List.of(
                humain,
                creerBot(0, new StrategiePrudente(hasard)),
                creerBot(1, new StrategieBluffeuse(hasard)),
                creerBot(2, new StrategieCalculatrice(hasard))), hasard);
        vue.setDelai(configuration.getDelaiMs());
        partie.ajouterObservateur(vue);
        partie.ajouterObservateur(journal);

        partie.demarrer();
        while (!partie.estTerminee()) {
            jouerTour(partie);
        }
        enregistrerResultat(humain);
    }

    private Joueur creerBot(int numero, StrategieIA strategie) {
        return new BotIA(NOMS_BOTS.get(numero), new Barillet(hasard), strategie,
                new StrategiePrudente(hasard));
    }

    private void jouerTour(Partie partie) {
        InfosTour infos = partie.getInfosTour();
        DecisionTour decision = partie.getJoueurCourant() instanceof BotIA bot
                ? bot.choisirAction(infos)
                : vue.demanderAction(infos);
        switch (decision.action()) {
            case POSER -> partie.jouerCartes(decision.cartes());
            case ACCUSER -> partie.accuser();
            case DEVILS_DEAL -> partie.devilsDeal();
        }
    }

    private void enregistrerResultat(Joueur humain) {
        try {
            scores.enregistrerPartie(humain.getNom(), humain.estVivant());
        } catch (IOException e) {
            vue.afficherErreur("Could not save the score: " + e.getMessage());
        }
    }

    private void montrerClassement() {
        try {
            vue.afficherClassement(scores.chargerClassement());
        } catch (IOException e) {
            vue.afficherErreur("Could not read the leaderboard: " + e.getMessage());
        }
    }

    private void reglerParametres() {
        try {
            String pseudo = vue.demanderPseudo(configuration.getPseudo());
            if (NOMS_BOTS.stream().anyMatch(pseudo::equalsIgnoreCase)) {
                throw new IllegalArgumentException("This name is reserved for a bot");
            }
            configuration.setPseudo(pseudo);
            configuration.setDelaiMs(vue.demanderDelai(configuration.getDelaiMs()));
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}
