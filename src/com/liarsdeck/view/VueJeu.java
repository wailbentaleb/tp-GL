package com.liarsdeck.view;

import com.liarsdeck.model.observer.Observateur;
import com.liarsdeck.model.persistence.Score;
import com.liarsdeck.model.strategy.DecisionTour;
import com.liarsdeck.model.strategy.InfosTour;
import java.util.List;

/**
 * Contrat de toute interface utilisateur. Le contrôleur ne connaît que ce type :
 * une vue Swing pourrait remplacer la console sans modifier le reste.
 */
public interface VueJeu extends Observateur {

    /** Affiche le menu principal et attend un choix valide. */
    ChoixMenu demanderChoixMenu();

    /** Demande à l'humain de poser des cartes ou d'accuser. */
    DecisionTour demanderAction(InfosTour infos);

    /** @return vrai si l'utilisateur veut rejouer */
    boolean demanderRejouer();

    /** @return le texte saisi, ou la valeur actuelle si rien n'est saisi */
    String demanderPseudo(String actuel);

    /** @return le délai saisi en millisecondes, ou la valeur actuelle si rien n'est saisi */
    int demanderDelai(int actuel);

    /** Affiche les scores, déjà triés. */
    void afficherClassement(List<Score> scores);

    /** Affiche un message d'erreur. */
    void afficherErreur(String message);

    /** Règle la pause faite après chaque événement affiché. */
    void setDelai(int millisecondes);
}
