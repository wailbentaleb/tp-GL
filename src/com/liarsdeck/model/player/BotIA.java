package com.liarsdeck.model.player;

import com.liarsdeck.model.strategy.DecisionTour;
import com.liarsdeck.model.strategy.InfosTour;
import com.liarsdeck.model.strategy.StrategieIA;
import java.util.Objects;

/**
 * Patron Stratégie : rôle <b>Contexte</b>.
 * Le bot délègue ses décisions à une {@link StrategieIA} qu'il peut remplacer en cours de partie.
 */
public class BotIA extends Joueur {

    /** Nombre de clics survécus à partir duquel le bot prend peur. */
    public static final int CLICS_AVANT_PEUR = 3;

    private final StrategieIA strategieDePeur;
    private StrategieIA strategie;

    /**
     * @param strategie       personnalité de départ
     * @param strategieDePeur comportement adopté après {@value #CLICS_AVANT_PEUR} clics survécus
     */
    public BotIA(String nom, Barillet barillet, StrategieIA strategie, StrategieIA strategieDePeur) {
        super(nom, barillet);
        this.strategieDePeur = Objects.requireNonNull(strategieDePeur);
        setStrategie(strategie);
    }

    /** Choisit l'action du tour selon la stratégie courante. */
    public DecisionTour choisirAction(InfosTour infos) {
        return strategie.deciderAction(infos);
    }

    @Override
    public boolean tirerBarillet() {
        boolean mortel = super.tirerBarillet();
        if (!mortel && getTirs() >= CLICS_AVANT_PEUR) {
            setStrategie(strategieDePeur);
        }
        return mortel;
    }

    /** Change la personnalité du bot, même en cours de partie. */
    public final void setStrategie(StrategieIA strategie) {
        this.strategie = Objects.requireNonNull(strategie);
    }

    /** @return la stratégie courante */
    public StrategieIA getStrategie() {
        return strategie;
    }

    @Override
    public boolean estHumain() {
        return false;
    }
}
