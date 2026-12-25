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
        /** Poser de 1 à 3 cartes. */
        POSER,
        /** Accuser l'auteur du dernier pli. */
        ACCUSER,
        /** Faire révéler les 4 dernières cartes. */
        DEVILS_DEAL
    }

    /** Copie la liste pour rendre la décision immuable. */
    public DecisionTour {
        cartes = List.copyOf(cartes);
    }

    /** @return la décision de poser ces cartes */
    public static DecisionTour poser(List<Carte> cartes) {
        return new DecisionTour(Action.POSER, cartes);
    }

    /** @return la décision d'accuser */
    public static DecisionTour accuser() {
        return new DecisionTour(Action.ACCUSER, List.of());
    }

    /** @return la décision de lancer un Devil's Deal */
    public static DecisionTour devilsDeal() {
        return new DecisionTour(Action.DEVILS_DEAL, List.of());
    }
}
