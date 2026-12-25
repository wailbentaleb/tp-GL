package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;
import java.util.Random;

/** Accuse dès que la probabilité que le pli soit honnête devient trop faible. */
public class StrategieCalculatrice extends StrategieBase {

    static final double SEUIL_ACCUSATION = 0.35;

    public StrategieCalculatrice(Random hasard) {
        super(hasard);
    }

    @Override
    protected boolean veutAccuser(InfosTour infos) {
        return probabiliteHonnete(infos) < SEUIL_ACCUSATION;
    }

    @Override
    protected List<Carte> choisirCartes(InfosTour infos) {
        return jouerHonnetement(infos);
    }
}
