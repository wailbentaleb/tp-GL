package com.liarsdeck.model.persistence;

import com.liarsdeck.model.observer.EvenementJeu;
import com.liarsdeck.model.observer.Observateur;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Patron Observateur : écrit chaque événement, avec l'heure, dans un fichier texte. */
public class JournalFichier implements Observateur {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path fichier;

    /** @param fichier fichier texte à compléter, créé si besoin */
    public JournalFichier(Path fichier) {
        this.fichier = fichier;
    }

    @Override
    public void actualiser(EvenementJeu evenement) {
        String ligne = LocalDateTime.now().format(FORMAT) + " | " + decrire(evenement);
        try {
            Files.createDirectories(fichier.toAbsolutePath().getParent());
            Files.write(fichier, List.of(ligne),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            // Le journal est secondaire : une erreur de disque ne doit pas arrêter la partie.
        }
    }

    private static String decrire(EvenementJeu evenement) {
        return switch (evenement) {
            case EvenementJeu.PartieDemarree e -> "GAME " + String.join(", ", e.joueurs());
            case EvenementJeu.MancheCommencee e -> "ROUND " + e.numero() + " target=" + e.cible()
                    + " first=" + e.premierJoueur();
            case EvenementJeu.PliPose e -> "PLAY " + e.joueur() + " plays " + e.nbCartes()
                    + " card(s), " + e.cartesRestantes() + " left";
            case EvenementJeu.Accusation e -> "CALL " + e.accusateur() + " -> " + e.accuse();
            case EvenementJeu.PliRevele e -> "REVEAL " + e.auteur() + " " + e.cartes()
                    + (e.honnete() ? " truth" : " lie");
            case EvenementJeu.DevilsDealAppele e -> "DEVIL'S DEAL " + e.joueur();
            case EvenementJeu.DevilsDealRevele e -> "REVEAL " + e.cartes().stream()
                    .map(c -> c.auteur() + ":" + c.rang()).toList()
                    + (e.mensonge() ? " lie" : " truth");
            case EvenementJeu.CartesEpuisees e -> "RESHUFFLE all cards played";
            case EvenementJeu.TirBarillet e -> "SHOT " + e.joueur() + " #" + e.numeroTir()
                    + (e.mortel() ? " BANG" : " CLICK");
            case EvenementJeu.PartieTerminee e -> "END " + e.joueur()
                    + (e.victoire() ? " wins" : " loses");
        };
    }
}
