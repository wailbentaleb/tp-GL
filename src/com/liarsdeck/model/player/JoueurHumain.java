package com.liarsdeck.model.player;

/** Joueur dont les décisions viennent de la vue, par l'intermédiaire du contrôleur. */
public class JoueurHumain extends Joueur {

    public JoueurHumain(String nom, Barillet barillet) {
        super(nom, barillet);
    }

    @Override
    public boolean estHumain() {
        return true;
    }
}
