package com.liarsdeck.model.strategy;

/** Patron Stratégie : contrat commun à toutes les personnalités de bots. */
public interface StrategieIA {

    /**
     * Choisit l'action à jouer.
     *
     * @param infos uniquement ce qu'un vrai joueur verrait à cette place
     */
    DecisionTour deciderAction(InfosTour infos);
}
