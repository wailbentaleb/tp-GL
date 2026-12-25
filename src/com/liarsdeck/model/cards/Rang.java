package com.liarsdeck.model.cards;

/** Rang d'une carte. Le {@link #JOKER} est valide quelle que soit la carte cible. */
public enum Rang {
    /** Roi. */
    KING,
    /** Dame. */
    QUEEN,
    /** As. */
    ACE,
    /** Atout, toujours valide. */
    JOKER;

    /** @return les rangs pouvant être tirés comme carte cible (tous sauf le Joker) */
    public static Rang[] cibles() {
        return new Rang[] {KING, QUEEN, ACE};
    }
}
