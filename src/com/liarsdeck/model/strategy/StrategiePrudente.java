package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;
import java.util.Random;

/** Joue honnêtement dès que possible et n'accuse que si le pli est presque impossible. */
public class StrategiePrudente extends StrategieBase {

    static final double SEUIL_ACCUSATION = 0.10;

    public StrategiePrudente(Random hasard) {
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
