package com.liarsdeck.model.game;

import com.liarsdeck.model.cards.Carte;
import com.liarsdeck.model.cards.LotCartes;
import com.liarsdeck.model.cards.Rang;
import com.liarsdeck.model.observer.EvenementJeu;
import com.liarsdeck.model.observer.SujetObservable;
import com.liarsdeck.model.player.Joueur;
import com.liarsdeck.model.strategy.InfosTour;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Moteur du jeu. Il applique les règles et refuse les coups illégaux, mais n'enchaîne pas
 * les tours lui-même : c'est le rôle du contrôleur. Il annonce tout ce qui se passe à ses
 * observateurs, sans connaître la console ni les fichiers.
 */
public class Partie extends SujetObservable {

    /** Nombre de cartes distribuées à chaque joueur par manche. */
    public static final int CARTES_PAR_JOUEUR = 3;
    /** Nombre maximal de cartes posées en un tour. */
    public static final int MAX_CARTES_PAR_PLI = 3;
    /** Nombre de cartes retournées par un Devil's Deal. */
    public static final int CARTES_DEVILS_DEAL = 4;
    private static final int TIRS_DEVILS_DEAL_PERDU = 2;
    private static final int MIN_JOUEURS = 2;
    private static final int MAX_JOUEURS = 4;

    private final List<Joueur> joueurs;
    private final Random hasard;
    private final Table table = new Table();
    private int indiceCourant;
    private int numeroManche;

    /**
     * @param joueurs de 2 à 4 joueurs, dans l'ordre de la table
     * @param hasard  source de hasard, fournie de l'extérieur pour rendre les tests reproductibles
     */
    public Partie(List<Joueur> joueurs, Random hasard) {
        if (joueurs.size() < MIN_JOUEURS || joueurs.size() > MAX_JOUEURS) {
            throw new IllegalArgumentException("Il faut de 2 à 4 joueurs");
        }
        this.joueurs = List.copyOf(joueurs);
        this.hasard = hasard;
    }

    /** Lance la partie ; le premier joueur est tiré au hasard. */
    public void demarrer() {
        if (numeroManche > 0) {
            throw new IllegalStateException("La partie a déjà commencé");
        }
        notifierObservateurs(new EvenementJeu.PartieDemarree(
                joueurs.stream().map(Joueur::getNom).toList()));
        indiceCourant = hasard.nextInt(joueurs.size());
        commencerManche();
    }

    /**
     * Le joueur courant pose des cartes face cachée. Si plus personne n'a de cartes, le paquet
     * est mélangé et une nouvelle manche commence sans que personne ne tire.
     *
     * @throws IllegalArgumentException si le nombre de cartes est invalide ou si elles ne sont pas en main
     * @throws IllegalStateException    si la partie n'est pas en cours
     */
    public void jouerCartes(List<Carte> cartes) {
        verifierEnCours();
        if (cartes.isEmpty() || cartes.size() > MAX_CARTES_PAR_PLI) {
            throw new IllegalArgumentException("Il faut poser de 1 à 3 cartes");
        }
        Joueur joueur = getJoueurCourant();
        table.poserPli(joueur, joueur.poser(cartes));
        notifierObservateurs(new EvenementJeu.PliPose(
                joueur.getNom(), cartes.size(), joueur.getMain().size()));
        if (joueurs.stream().noneMatch(this::peutJouer)) {
            notifierObservateurs(new EvenementJeu.CartesEpuisees());
            do {
                avancer();
            } while (!getJoueurCourant().estVivant());
            commencerManche();
            return;
        }
        do {
            avancer();
        } while (!peutJouer(getJoueurCourant()));
    }

    /**
     * Le joueur courant accuse l'auteur du dernier pli. Le perdant tire sur son barillet,
     * puis une nouvelle manche commence si la partie continue.
     *
     * @throws IllegalStateException si aucun autre joueur n'a posé de pli
     */
    public void accuser() {
        verifierEnCours();
        if (!peutAccuser()) {
            throw new IllegalStateException("Aucun pli à accuser");
        }
        Joueur accusateur = getJoueurCourant();
        Joueur accuse = table.getAuteurDernierPli();
        notifierObservateurs(new EvenementJeu.Accusation(
                accusateur.getNom(), accuse.getNom()));

        boolean honnete = table.dernierPliHonnete();
        notifierObservateurs(new EvenementJeu.PliRevele(accuse.getNom(),
                table.getDernierPli().getCartes().stream().map(Carte::getRang).toList(),
                table.getCarteCible(), honnete));

        Joueur perdant = honnete ? accusateur : accuse;
        tirer(perdant);
        terminerManche(perdant);
    }

    /**
     * Le joueur courant lance un Devil's Deal : les 4 dernières cartes de la manche sont retournées.
     * Si un autre joueur a menti, tous les autres tirent une fois. Sinon, celui qui a appelé tire
     * deux fois de suite. Ses propres mensonges ne comptent pas, sinon il gagnerait à coup sûr.
     * Chaque joueur ne peut le lancer qu'une fois par partie.
     *
     * @throws IllegalStateException si {@link #peutDevilsDeal()} est faux
     */
    public void devilsDeal() {
        verifierEnCours();
        if (!peutDevilsDeal()) {
            throw new IllegalStateException("Devil's Deal impossible pour le moment");
        }
        Joueur appelant = getJoueurCourant();
        appelant.utiliserDevilsDeal();
        notifierObservateurs(new EvenementJeu.DevilsDealAppele(appelant.getNom()));

        boolean mensonge = cartesDesAutres().stream()
                .anyMatch(c -> !c.estValidePour(table.getCarteCible()));
        notifierObservateurs(new EvenementJeu.DevilsDealRevele(appelant.getNom(),
                table.dernieresCartes(CARTES_DEVILS_DEAL).stream()
                        .map(c -> new EvenementJeu.CarteRevelee(auteurDe(c).getNom(), c.getRang(),
                                c.estValidePour(table.getCarteCible())))
                        .toList(), mensonge));

        if (mensonge) {
            joueurs.stream().filter(j -> j != appelant && j.estVivant()).forEach(this::tirer);
        } else {
            for (int i = 0; i < TIRS_DEVILS_DEAL_PERDU && appelant.estVivant(); i++) {
                tirer(appelant);
            }
        }
        terminerManche(appelant);
    }

    /**
     * @return vrai si le joueur courant n'a pas encore utilisé son Devil's Deal et si la manche
     *         compte au moins 4 cartes posées, dont une visée d'un autre joueur
     */
    public boolean peutDevilsDeal() {
        return !getJoueurCourant().aUtiliseDevilsDeal()
                && table.getPile().compter() >= CARTES_DEVILS_DEAL
                && !cartesDesAutres().isEmpty();
    }

    /** @return parmi les 4 dernières cartes posées, celles des autres joueurs */
    private List<Carte> cartesDesAutres() {
        return table.dernieresCartes(CARTES_DEVILS_DEAL).stream()
                .filter(c -> auteurDe(c) != getJoueurCourant()).toList();
    }

    private Joueur auteurDe(Carte carte) {
        return joueurs.stream().filter(j -> j.getCartesPosees().contains(carte))
                .findFirst().orElseThrow();
    }

    private void tirer(Joueur joueur) {
        boolean mortel = joueur.tirerBarillet();
        notifierObservateurs(new EvenementJeu.TirBarillet(
                joueur.getNom(), joueur.getTirs(), mortel));
    }

    /** Termine la partie, ou lance une manche commencée par ce joueur ou le prochain vivant. */
    private void terminerManche(Joueur premier) {
        if (estTerminee()) {
            Joueur concerne = joueurs.stream().filter(Joueur::estHumain).findFirst()
                    .orElseGet(this::premierVivant);
            notifierObservateurs(new EvenementJeu.PartieTerminee(
                    concerne.getNom(), concerne.estVivant()));
            return;
        }
        indiceCourant = joueurs.indexOf(premier);
        while (!getJoueurCourant().estVivant()) {
            avancer();
        }
        commencerManche();
    }

    private void commencerManche() {
        numeroManche++;
        LotCartes paquet = LotCartes.creerPaquet();
        paquet.melanger(hasard);
        Iterator<Carte> pioche = paquet.getCartes().iterator();
        for (Joueur joueur : joueurs) {
            joueur.preparerManche();
            for (int i = 0; joueur.estVivant() && i < CARTES_PAR_JOUEUR; i++) {
                joueur.recevoir(pioche.next());
            }
        }
        Rang[] cibles = Rang.cibles();
        table.nouvelleManche(cibles[hasard.nextInt(cibles.length)]);
        notifierObservateurs(new EvenementJeu.MancheCommencee(
                numeroManche, table.getCarteCible(), getJoueurCourant().getNom()));
    }

    /** @return vrai si l'humain est mort ou s'il ne reste qu'un survivant */
    public boolean estTerminee() {
        return joueurs.stream().anyMatch(j -> j.estHumain() && !j.estVivant())
                || joueurs.stream().filter(Joueur::estVivant).count() == 1;
    }

    /** @return vrai si le dernier pli existe et a été posé par un autre joueur */
    public boolean peutAccuser() {
        return table.aUnPli() && table.getAuteurDernierPli() != getJoueurCourant();
    }

    /** @return le joueur dont c'est le tour */
    public Joueur getJoueurCourant() {
        return joueurs.get(indiceCourant);
    }

    /** @return ce que le joueur courant a le droit de voir */
    public InfosTour getInfosTour() {
        Joueur joueur = getJoueurCourant();
        boolean pli = peutAccuser();
        return new InfosTour(
                joueur.getMain(),
                joueur.getCartesPosees(),
                table.getCarteCible(),
                pli ? table.getDernierPli().compter() : 0,
                pli ? table.getAuteurDernierPli().getMain().size() : 0,
                peutDevilsDeal() ? cartesDesAutres().size() : 0,
                joueurs.stream().map(j -> new InfosTour.EtatJoueur(
                        j.getNom(), j.estVivant(), j.getMain().size(), j.getTirs())).toList());
    }

    private boolean peutJouer(Joueur joueur) {
        return joueur.estVivant() && !joueur.getMain().isEmpty();
    }

    private void avancer() {
        indiceCourant = (indiceCourant + 1) % joueurs.size();
    }

    private Joueur premierVivant() {
        return joueurs.stream().filter(Joueur::estVivant).findFirst().orElseThrow();
    }

    private void verifierEnCours() {
        if (numeroManche == 0 || estTerminee()) {
            throw new IllegalStateException("Aucune partie en cours");
        }
    }
}
