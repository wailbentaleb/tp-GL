package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.List;
import java.util.Random;

/** Bluffe souvent et accuse à l'instinct, sans calculer. */
public class StrategieBluffeuse extends StrategieBase {

    static final double TAUX_BLUFF = 0.60;
    static final double TAUX_ACCUSATION = 0.20;
    static final double TAUX_DEVILS_DEAL = 0.15;

    /** @param hasard source de hasard partagée avec la partie */
    public StrategieBluffeuse(Random hasard) {
        super(hasard);
    }

    @Override
    protected boolean veutAccuser(InfosTour infos) {
        return hasard.nextDouble() < TAUX_ACCUSATION;
    }

    @Override
    protected boolean veutDevilsDeal(InfosTour infos) {
        return hasard.nextDouble() < TAUX_DEVILS_DEAL;
    }

    @Override
    protected List<Carte> choisirCartes(InfosTour infos) {
        List<Carte> fausses = fausses(infos);
        if (!fausses.isEmpty() && hasard.nextDouble() < TAUX_BLUFF) {
            return piocher(fausses, 3);
        }
        return jouerHonnetement(infos);
    }
}
