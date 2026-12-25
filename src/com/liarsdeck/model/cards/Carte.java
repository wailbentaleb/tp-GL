package com.liarsdeck.model.cards;

import java.util.List;
import java.util.Objects;

/**
 * Patron Composite : rôle <b>Feuille</b>.
 * Deux cartes de même rang restent deux objets distincts (égalité par identité).
 */
public final class Carte implements ComposantCarte {

    private final Rang rang;

    /** @param rang rang de la carte, non nul */
    public Carte(Rang rang) {
        this.rang = Objects.requireNonNull(rang);
    }

    /** @return le rang de la carte */
    public Rang getRang() {
        return rang;
    }

    @Override
    public int compter() {
        return 1;
    }

    @Override
    public boolean estValidePour(Rang cible) {
        return rang == cible || rang == Rang.JOKER;
    }

    @Override
    public List<Carte> getCartes() {
        return List.of(this);
    }

    @Override
    public String toString() {
        return rang.name();
    }
}
