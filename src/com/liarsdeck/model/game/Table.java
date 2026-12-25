package com.liarsdeck.model.game;

import com.liarsdeck.model.cards.LotCartes;
import com.liarsdeck.model.cards.Rang;
import com.liarsdeck.model.player.Joueur;

/** État d'une manche : la carte cible et la pile centrale, faite de plis successifs. */
public class Table {

    private Rang carteCible;
    private LotCartes pile = new LotCartes();
    private LotCartes dernierPli;
    private Joueur auteurDernierPli;

    /** Vide la table et fixe la nouvelle carte cible. */
    public void nouvelleManche(Rang cible) {
        carteCible = cible;
        pile = new LotCartes();
        dernierPli = null;
        auteurDernierPli = null;
    }

    /** Pose un pli sur la pile : il devient le seul pli accusable. */
    public void poserPli(Joueur auteur, LotCartes pli) {
        pile.ajouter(pli);
        dernierPli = pli;
        auteurDernierPli = auteur;
    }

    public boolean aUnPli() {
        return dernierPli != null;
    }

    /** @return vrai si toutes les cartes du dernier pli sont valides */
    public boolean dernierPliHonnete() {
        return dernierPli.estValidePour(carteCible);
    }

    public Rang getCarteCible() {
        return carteCible;
    }

    public LotCartes getPile() {
        return pile;
    }

    public LotCartes getDernierPli() {
        return dernierPli;
    }

    public Joueur getAuteurDernierPli() {
        return auteurDernierPli;
    }
}
