package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;

/**
 * Action choisie par un joueur, humain ou bot.
 *
 * @param action ce que le joueur veut faire
 * @param cartes cartes à poser (liste vide pour les autres actions)
 */
public record DecisionTour(Action action, List<Carte> cartes) {

    /** Actions possibles pendant un tour. */
    public enum Action {
        POSER, ACCUSER, DEVILS_DEAL
    }

    public DecisionTour {
        cartes = List.copyOf(cartes);
    }

    public static DecisionTour poser(List<Carte> cartes) {
        return new DecisionTour(Action.POSER, cartes);
    }

    public static DecisionTour accuser() {
        return new DecisionTour(Action.ACCUSER, List.of());
    }

    public static DecisionTour devilsDeal() {
        return new DecisionTour(Action.DEVILS_DEAL, List.of());
    }
}
