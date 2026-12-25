package com.liarsdeck.model.player;

/** Joueur dont les décisions viennent de la vue, par l'intermédiaire du contrôleur. */
public class JoueurHumain extends Joueur {

    /** Crée le joueur humain avec son barillet. */
    public JoueurHumain(String nom, Barillet barillet) {
        super(nom, barillet);
    }

    @Override
    public boolean estHumain() {
        return true;
    }
}
