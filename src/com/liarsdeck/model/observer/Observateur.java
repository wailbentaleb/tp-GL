package com.liarsdeck.model.observer;

/** Patron Observateur : reçoit les événements émis par un {@link SujetObservable}. */
public interface Observateur {

    /** Réagit à un événement de la partie. */
    void actualiser(EvenementJeu evenement);
}
