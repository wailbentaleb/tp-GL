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

    public static final int CARTES_PAR_JOUEUR = 5;
    public static final int MAX_CARTES_PAR_PLI = 3;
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
     * Le joueur courant pose des cartes face cachée.
     *
     * @throws IllegalArgumentException si le nombre de cartes est invalide ou si elles ne sont pas en main
     * @throws IllegalStateException    si la partie n'est pas en cours ou si le joueur doit accuser
     */
    public void jouerCartes(List<Carte> cartes) {
        verifierEnCours();
        if (doitAccuser()) {
            throw new IllegalStateException("Le dernier joueur avec des cartes doit accuser");
        }
        if (cartes.isEmpty() || cartes.size() > MAX_CARTES_PAR_PLI) {
            throw new IllegalArgumentException("Il faut poser de 1 à 3 cartes");
        }
        Joueur joueur = getJoueurCourant();
        table.poserPli(joueur, joueur.poser(cartes));
        notifierObservateurs(new EvenementJeu.PliPose(
                joueur.getNom(), cartes.size(), joueur.getMain().size()));
        do {
            avancer();
        } while (!peutJouer(getJoueurCourant()));
    }

    /**
     * Le joueur courant accuse l'auteur du dernier pli. Le perdant tire sur son barillet,
     * puis une nouvelle manche commence si la partie continue.
     *
     * @throws IllegalStateException si aucun pli n'a été posé
     */
    public void accuser() {
        verifierEnCours();
        if (!table.aUnPli()) {
            throw new IllegalStateException("Aucun pli à accuser");
        }
        Joueur accusateur = getJoueurCourant();
        Joueur accuse = table.getAuteurDernierPli();
        notifierObservateurs(new EvenementJeu.Accusation(
                accusateur.getNom(), accuse.getNom(), doitAccuser()));

        boolean honnete = table.dernierPliHonnete();
        notifierObservateurs(new EvenementJeu.PliRevele(accuse.getNom(),
                table.getDernierPli().getCartes().stream().map(Carte::getRang).toList(),
                table.getCarteCible(), honnete));

        faireTirer(honnete ? accusateur : accuse);
    }

    private void faireTirer(Joueur perdant) {
        boolean mortel = perdant.tirerBarillet();
        notifierObservateurs(new EvenementJeu.TirBarillet(
                perdant.getNom(), perdant.getTirs(), mortel));

        if (estTerminee()) {
            Joueur concerne = joueurs.stream().filter(Joueur::estHumain).findFirst()
                    .orElseGet(this::premierVivant);
            notifierObservateurs(new EvenementJeu.PartieTerminee(
                    concerne.getNom(), concerne.estVivant()));
            return;
        }
        indiceCourant = joueurs.indexOf(perdant);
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

    /** Règle anti-blocage : vrai si le joueur courant est le seul à avoir encore des cartes. */
    public boolean doitAccuser() {
        return table.aUnPli() && joueurs.stream().filter(this::peutJouer).count() == 1;
    }

    public Joueur getJoueurCourant() {
        return joueurs.get(indiceCourant);
    }

    /** @return ce que le joueur courant a le droit de voir */
    public InfosTour getInfosTour() {
        Joueur joueur = getJoueurCourant();
        boolean pli = table.aUnPli();
        return new InfosTour(
                joueur.getMain(),
                joueur.getCartesPosees(),
                table.getCarteCible(),
                pli ? table.getDernierPli().compter() : 0,
                pli ? table.getAuteurDernierPli().getMain().size() : 0,
                doitAccuser(),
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
