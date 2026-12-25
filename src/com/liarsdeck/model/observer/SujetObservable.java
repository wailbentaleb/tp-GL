package com.liarsdeck.model.observer;

import java.util.ArrayList;
import java.util.List;

/** Patron Observateur : rôle <b>Sujet</b>. Il ignore qui l'écoute. */
public abstract class SujetObservable {

    private final List<Observateur> observateurs = new ArrayList<>();

    public void ajouterObservateur(Observateur observateur) {
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void retirerObservateur(Observateur observateur) {
        observateurs.remove(observateur);
    }

    protected void notifierObservateurs(EvenementJeu evenement) {
        List.copyOf(observateurs).forEach(o -> o.actualiser(evenement));
    }
}
