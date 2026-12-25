package com.liarsdeck.model.cards;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Patron Composite : rôle <b>Composite</b>.
 * Sert de paquet, de main, de pli, et de pile centrale. La pile contient des plis,
 * qui contiennent eux-mêmes des cartes : les opérations sont donc récursives.
 */
public class LotCartes implements ComposantCarte {

    private static final int CARTES_PAR_RANG = 6;
    private static final int NB_JOKERS = 2;

    private final List<ComposantCarte> elements = new ArrayList<>();

    /** Crée un lot vide. */
    public LotCartes() {
    }

    /** Crée un lot contenant les éléments donnés. */
    public LotCartes(Collection<? extends ComposantCarte> elements) {
        this.elements.addAll(elements);
    }

    /** @return un paquet neuf et non mélangé : 6 rois, 6 dames, 6 as et 2 jokers */
    public static LotCartes creerPaquet() {
        LotCartes paquet = new LotCartes();
        for (Rang rang : Rang.cibles()) {
            for (int i = 0; i < CARTES_PAR_RANG; i++) {
                paquet.ajouter(new Carte(rang));
            }
        }
        for (int i = 0; i < NB_JOKERS; i++) {
            paquet.ajouter(new Carte(Rang.JOKER));
        }
        return paquet;
    }

    /** Ajoute une carte ou un autre lot. */
    public void ajouter(ComposantCarte composant) {
        if (composant == this) {
            throw new IllegalArgumentException("Un lot ne peut pas se contenir lui-même");
        }
        elements.add(composant);
    }

    /**
     * Retire un élément direct de ce lot.
     *
     * @return vrai si l'élément était présent
     */
    public boolean retirer(ComposantCarte composant) {
        return elements.remove(composant);
    }

    /** Retire tous les éléments. */
    public void vider() {
        elements.clear();
    }

    /** Mélange les éléments avec la source de hasard fournie. */
    public void melanger(Random hasard) {
        Collections.shuffle(elements, hasard);
    }

    /** @return vrai si le lot ne contient aucune carte */
    public boolean estVide() {
        return compter() == 0;
    }

    @Override
    public int compter() {
        return elements.stream().mapToInt(ComposantCarte::compter).sum();
    }

    @Override
    public boolean estValidePour(Rang cible) {
        return elements.stream().allMatch(e -> e.estValidePour(cible));
    }

    @Override
    public List<Carte> getCartes() {
        return elements.stream().flatMap(e -> e.getCartes().stream()).toList();
    }
}
