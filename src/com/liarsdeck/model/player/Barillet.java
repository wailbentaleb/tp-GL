package com.liarsdeck.model.player;

import java.util.Random;

/**
 * Barillet de 6 chambres contenant une seule balle. Il n'est jamais remélangé :
 * le risque augmente à chaque tir et le sixième est forcément mortel.
 */
public class Barillet {

    /** Nombre de chambres du barillet. */
    public static final int NB_CHAMBRES = 6;

    private final int chambreBalle;
    private int positionActuelle = 0;

    /** Place la balle au hasard. */
    public Barillet(Random hasard) {
        this(hasard.nextInt(NB_CHAMBRES));
    }

    /**
     * Place la balle dans une chambre précise.
     *
     * @param chambreBalle indice de 0 (premier tir mortel) à 5
     */
    public Barillet(int chambreBalle) {
        if (chambreBalle < 0 || chambreBalle >= NB_CHAMBRES) {
            throw new IllegalArgumentException("Chambre invalide : " + chambreBalle);
        }
        this.chambreBalle = chambreBalle;
    }

    /**
     * Presse la détente puis avance d'une chambre.
     *
     * @return vrai si la balle est partie
     */
    public boolean tirer() {
        if (positionActuelle > chambreBalle) {
            throw new IllegalStateException("La balle a déjà été tirée");
        }
        return positionActuelle++ == chambreBalle;
    }

    /** @return le nombre de tirs déjà effectués */
    public int getTirs() {
        return positionActuelle;
    }
}
