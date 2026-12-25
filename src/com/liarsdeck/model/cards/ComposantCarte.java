package com.liarsdeck.model.cards;

import java.util.List;

/**
 * Patron Composite : rôle <b>Composant</b>.
 * Permet de traiter de la même façon une carte seule et un ensemble de cartes.
 */
public interface ComposantCarte {

    /** @return le nombre total de cartes contenues dans ce composant */
    int compter();

    /**
     * @param cible la carte cible de la manche
     * @return vrai si toutes les cartes du composant sont valides pour cette cible
     */
    boolean estValidePour(Rang cible);

    /** @return toutes les cartes du composant, à plat, dans l'ordre */
    List<Carte> getCartes();
}
