package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;
import java.util.Random;

/** Accuse dès que la probabilité que le pli soit honnête devient trop faible. */
public class StrategieCalculatrice extends StrategieBase {

    static final double SEUIL_ACCUSATION = 0.45;
    static final double SEUIL_DEVILS_DEAL = 0.60;

    /** @param hasard source de hasard partagée avec la partie */
    public StrategieCalculatrice(Random hasard) {
        super(hasard);
    }

    @Override
    protected boolean veutAccuser(InfosTour infos) {
        return probabiliteHonnete(infos) < SEUIL_ACCUSATION;
    }

    @Override
    protected boolean veutDevilsDeal(InfosTour infos) {
        return probabiliteTableHonnete(infos) < SEUIL_DEVILS_DEAL;
    }

    @Override
    protected List<Carte> choisirCartes(InfosTour infos) {
        return jouerHonnetement(infos);
    }
}
