package com.liarsdeck.model.observer;

import java.util.ArrayList;
import java.util.List;

/** Patron Observateur : rôle <b>Sujet</b>. Il ignore qui l'écoute. */
public abstract class SujetObservable {

    private final List<Observateur> observateurs = new ArrayList<>();

    /** Abonne un observateur ; sans effet s'il l'est déjà. */
    public void ajouterObservateur(Observateur observateur) {
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    /** Désabonne un observateur. */
    public void retirerObservateur(Observateur observateur) {
        observateurs.remove(observateur);
    }

    /** Transmet un événement à tous les observateurs, dans l'ordre d'abonnement. */
    protected void notifierObservateurs(EvenementJeu evenement) {
        List.copyOf(observateurs).forEach(o -> o.actualiser(evenement));
    }
}
