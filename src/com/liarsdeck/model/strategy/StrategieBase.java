package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Outils communs aux stratégies : tri de la main et estimation des probabilités. */
abstract class StrategieBase implements StrategieIA {

    private static final int TAILLE_PAQUET = 20;
    private static final int CARTES_VALIDES = 8;
    private static final int MAX_CARTES = 3;

    protected final Random hasard;

    protected StrategieBase(Random hasard) {
        this.hasard = hasard;
    }

    @Override
    public final DecisionTour deciderAction(InfosTour infos) {
        if (infos.peutDevilsDeal() && veutDevilsDeal(infos)) {
            return DecisionTour.devilsDeal();
        }
        if (infos.peutAccuser() && veutAccuser(infos)) {
            return DecisionTour.accuser();
        }
        return DecisionTour.poser(choisirCartes(infos));
    }

    /** Appelée seulement quand un pli peut être accusé. */
    protected abstract boolean veutAccuser(InfosTour infos);

    /** Appelée seulement quand un Devil's Deal est possible. */
    protected abstract boolean veutDevilsDeal(InfosTour infos);

    /** @return de 1 à 3 cartes de la main */
    protected abstract List<Carte> choisirCartes(InfosTour infos);

    protected static List<Carte> valides(InfosTour infos) {
        return infos.main().stream().filter(c -> c.estValidePour(infos.cible())).toList();
    }

    protected static List<Carte> fausses(InfosTour infos) {
        return infos.main().stream().filter(c -> !c.estValidePour(infos.cible())).toList();
    }

    /** Prend au hasard de 1 à {@code max} cartes parmi celles proposées. */
    protected List<Carte> piocher(List<Carte> cartes, int max) {
        List<Carte> melange = new ArrayList<>(cartes);
        Collections.shuffle(melange, hasard);
        int limite = Math.min(Math.min(max, MAX_CARTES), melange.size());
        return melange.subList(0, 1 + hasard.nextInt(limite));
    }

    /**
     * Joue honnêtement si possible, sinon bluffe avec une seule carte.
     */
    protected List<Carte> jouerHonnetement(InfosTour infos) {
        List<Carte> valides = valides(infos);
        return valides.isEmpty() ? piocher(fausses(infos), 1) : piocher(valides, MAX_CARTES);
    }

    /**
     * Probabilité que l'auteur du dernier pli ait eu assez de cartes valides pour être honnête.
     * Loi hypergéométrique : ses cartes sont tirées parmi toutes celles que le bot ne connaît pas.
     */
    static double probabiliteHonnete(InfosTour infos) {
        return probabiliteAuMoins(infos, infos.tailleDernierPli(),
                infos.cartesRestantesAuteur() + infos.tailleDernierPli());
    }

    /**
     * Probabilité que les autres joueurs aient eu, ensemble, assez de cartes valides pour que
     * toutes leurs cartes visées par le Devil's Deal soient honnêtes.
     */
    static double probabiliteTableHonnete(InfosTour infos) {
        int cartesDesAutres = infos.joueurs().stream()
                .mapToInt(InfosTour.EtatJoueur::nbCartes).sum() - infos.main().size();
        return probabiliteAuMoins(infos, infos.cartesDevilsDeal(),
                infos.cartesDevilsDeal() + cartesDesAutres);
    }

    /** Probabilité d'avoir au moins {@code voulues} cartes valides parmi {@code tirees} inconnues. */
    private static double probabiliteAuMoins(InfosTour infos, int voulues, int tirees) {
        List<Carte> connues = new ArrayList<>(infos.main());
        connues.addAll(infos.cartesPosees());
        int validesConnues = (int) connues.stream()
                .filter(c -> c.estValidePour(infos.cible())).count();

        int inconnues = TAILLE_PAQUET - connues.size();
        int validesInconnues = CARTES_VALIDES - validesConnues;

        double favorables = 0;
        for (int k = voulues; k <= tirees; k++) {
            favorables += combinaisons(validesInconnues, k)
                    * combinaisons(inconnues - validesInconnues, tirees - k);
        }
        return favorables / combinaisons(inconnues, tirees);
    }

    private static double combinaisons(int n, int k) {
        if (k < 0 || k > n) {
            return 0;
        }
        double resultat = 1;
        for (int i = 1; i <= k; i++) {
            resultat = resultat * (n - k + i) / i;
        }
        return resultat;
    }
}
