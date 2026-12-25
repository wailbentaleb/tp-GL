package com.liarsdeck.model.observer;

import com.liarsdeck.model.cards.Rang;
import java.util.List;

/**
 * Événement émis par la partie. Il transporte des données, jamais de texte :
 * chaque observateur choisit comment les présenter.
 */
public sealed interface EvenementJeu {

    /** La partie commence avec ces joueurs. */
    record PartieDemarree(List<String> joueurs) implements EvenementJeu {
    }

    /** Les cartes sont distribuées et la cible est tirée. */
    record MancheCommencee(int numero, Rang cible, String premierJoueur) implements EvenementJeu {
    }

    /** Un joueur a posé des cartes face cachée. */
    record PliPose(String joueur, int nbCartes, int cartesRestantes) implements EvenementJeu {
    }

    /** Un joueur crie « LIAR! ». */
    record Accusation(String accusateur, String accuse) implements EvenementJeu {
    }

    /** Le pli accusé est retourné. */
    record PliRevele(String auteur, List<Rang> cartes, Rang cible, boolean honnete)
            implements EvenementJeu {
    }

    /** Toutes les mains sont vides : le paquet va être mélangé et redistribué. */
    record CartesEpuisees() implements EvenementJeu {
    }

    /** Un joueur a tiré sur lui-même. */
    record TirBarillet(String joueur, int numeroTir, boolean mortel) implements EvenementJeu {
    }

    /**
     * La partie est finie.
     *
     * @param joueur   l'humain, ou le survivant dans une partie sans humain
     * @param victoire vrai si ce joueur a gagné
     */
    record PartieTerminee(String joueur, boolean victoire) implements EvenementJeu {
    }
}
