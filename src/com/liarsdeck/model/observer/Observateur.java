package com.liarsdeck.model.observer;

/** Patron Observateur : reçoit les événements émis par un {@link SujetObservable}. */
public interface Observateur {

    void actualiser(EvenementJeu evenement);
}
