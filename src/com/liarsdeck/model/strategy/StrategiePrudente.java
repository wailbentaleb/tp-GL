package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;
import java.util.Random;

/** Joue honnêtement dès que possible et n'accuse que si le pli est peu crédible. */
public class StrategiePrudente extends StrategieBase {

    static final double SEUIL_ACCUSATION = 0.30;
    static final double SEUIL_DEVILS_DEAL = 0.40;

    /** @param hasard source de hasard partagée avec la partie */
    public StrategiePrudente(Random hasard) {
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
