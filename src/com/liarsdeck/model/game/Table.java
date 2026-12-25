package com.liarsdeck.model.game;

import com.liarsdeck.model.cards.Carte;
import com.liarsdeck.model.cards.LotCartes;
import com.liarsdeck.model.cards.Rang;
import com.liarsdeck.model.player.Joueur;
import java.util.List;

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

    /** @return vrai si au moins un pli a été posé pendant la manche */
    public boolean aUnPli() {
        return dernierPli != null;
    }

    /** @return vrai si toutes les cartes du dernier pli sont valides */
    public boolean dernierPliHonnete() {
        return dernierPli.estValidePour(carteCible);
    }

    /** @return au plus {@code nombre} cartes, les dernières posées sur la pile, tous plis confondus */
    public List<Carte> dernieresCartes(int nombre) {
        List<Carte> cartes = pile.getCartes();
        return cartes.subList(Math.max(0, cartes.size() - nombre), cartes.size());
    }

    /** @return la carte cible de la manche */
    public Rang getCarteCible() {
        return carteCible;
    }

    /** @return la pile centrale, composée de plis */
    public LotCartes getPile() {
        return pile;
    }

    /** @return le dernier pli posé, ou null */
    public LotCartes getDernierPli() {
        return dernierPli;
    }

    /** @return le joueur qui a posé le dernier pli, ou null */
    public Joueur getAuteurDernierPli() {
        return auteurDernierPli;
    }
}
