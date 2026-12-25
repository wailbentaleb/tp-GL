package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;

/**
 * Action choisie par un joueur, humain ou bot.
 *
 * @param accusation vrai pour accuser, faux pour poser des cartes
 * @param cartes     cartes à poser (liste vide pour une accusation)
 */
public record DecisionTour(boolean accusation, List<Carte> cartes) {

    public DecisionTour {
        cartes = List.copyOf(cartes);
    }

    public static DecisionTour accuser() {
        return new DecisionTour(true, List.of());
    }

    public static DecisionTour poser(List<Carte> cartes) {
        return new DecisionTour(false, cartes);
    }
}
