package com.liarsdeck.model.strategy;

import com.liarsdeck.model.cards.Carte;
import com.liarsdeck.model.cards.Rang;
import java.util.List;

/**
 * Ce que le joueur courant a le droit de savoir. Le contenu du dernier pli n'y figure pas :
 * les bots ne peuvent donc pas tricher.
 *
 * @param main                  cartes en main du joueur courant
 * @param cartesPosees          cartes que lui-même a posées pendant la manche
 * @param cible                 carte cible de la manche
 * @param tailleDernierPli      nombre de cartes du dernier pli, 0 s'il ne peut pas être accusé
 * @param cartesRestantesAuteur nombre de cartes encore en main de l'auteur du dernier pli
 * @param cartesDevilsDeal      cartes des autres joueurs visées par un Devil's Deal, 0 s'il est impossible
 * @param joueurs               état public de tous les joueurs
 */
public record InfosTour(
        List<Carte> main,
        List<Carte> cartesPosees,
        Rang cible,
        int tailleDernierPli,
        int cartesRestantesAuteur,
        int cartesDevilsDeal,
        List<EtatJoueur> joueurs) {

    /** État visible d'un joueur. */
    public record EtatJoueur(String nom, boolean vivant, int nbCartes, int tirs) {
    }

    /** Copie les listes pour rendre les informations immuables. */
    public InfosTour {
        main = List.copyOf(main);
        cartesPosees = List.copyOf(cartesPosees);
        joueurs = List.copyOf(joueurs);
    }

    /** @return vrai si un pli peut être accusé */
    public boolean peutAccuser() {
        return tailleDernierPli > 0;
    }

    /** @return vrai si un Devil's Deal peut être lancé */
    public boolean peutDevilsDeal() {
        return cartesDevilsDeal > 0;
    }
}
