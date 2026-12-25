package com.liarsdeck.model.player;

import com.liarsdeck.model.cards.Carte;
import com.liarsdeck.model.cards.LotCartes;
import java.util.List;
import java.util.Objects;

/** Joueur assis à la table : il est composé d'une main de cartes et d'un barillet. */
public abstract class Joueur {

    private final String nom;
    private final Barillet barillet;
    private final LotCartes main = new LotCartes();
    private final LotCartes cartesPosees = new LotCartes();
    private boolean vivant = true;
    private boolean devilsDealUtilise = false;

    /** Crée un joueur vivant, sans cartes. */
    protected Joueur(String nom, Barillet barillet) {
        this.nom = Objects.requireNonNull(nom);
        this.barillet = Objects.requireNonNull(barillet);
    }

    /** @return vrai si ce joueur est contrôlé par une personne */
    public abstract boolean estHumain();

    /** Vide la main et l'historique des cartes posées avant une nouvelle manche. */
    public void preparerManche() {
        main.vider();
        cartesPosees.vider();
    }

    /** Ajoute une carte distribuée à la main. */
    public void recevoir(Carte carte) {
        main.ajouter(carte);
    }

    /**
     * Retire des cartes de la main pour former un pli.
     *
     * @throws IllegalArgumentException si une carte n'est pas en main ; la main reste alors intacte
     */
    public LotCartes poser(List<Carte> cartes) {
        if (cartes.stream().distinct().count() != cartes.size()
                || !main.getCartes().containsAll(cartes)) {
            throw new IllegalArgumentException("Ces cartes ne sont pas dans la main de " + nom);
        }
        cartes.forEach(main::retirer);
        LotCartes pli = new LotCartes(cartes);
        cartesPosees.ajouter(pli);
        return pli;
    }

    /**
     * Le joueur tire sur lui-même avec son barillet.
     *
     * @return vrai si le tir est mortel
     */
    public boolean tirerBarillet() {
        if (!vivant) {
            throw new IllegalStateException(nom + " est déjà éliminé");
        }
        boolean mortel = barillet.tirer();
        vivant = !mortel;
        return mortel;
    }

    /** Consomme le seul Devil's Deal du joueur pour cette partie. */
    public void utiliserDevilsDeal() {
        if (devilsDealUtilise) {
            throw new IllegalStateException(nom + " a déjà utilisé son Devil's Deal");
        }
        devilsDealUtilise = true;
    }

    /** @return vrai si le joueur a déjà lancé un Devil's Deal dans cette partie */
    public boolean aUtiliseDevilsDeal() {
        return devilsDealUtilise;
    }

    /** @return le nom affiché */
    public String getNom() {
        return nom;
    }

    /** @return vrai si le joueur n'est pas éliminé */
    public boolean estVivant() {
        return vivant;
    }

    /** @return une copie des cartes en main */
    public List<Carte> getMain() {
        return main.getCartes();
    }

    /** @return les cartes que ce joueur a posées depuis le début de la manche */
    public List<Carte> getCartesPosees() {
        return cartesPosees.getCartes();
    }

    /** @return le nombre de tirs déjà subis */
    public int getTirs() {
        return barillet.getTirs();
    }
}
