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
            case EvenementJeu.PartieDemarree e -> "PARTIE " + String.join(", ", e.joueurs());
            case EvenementJeu.MancheCommencee e -> "MANCHE " + e.numero() + " cible=" + e.cible()
                    + " premier=" + e.premierJoueur();
            case EvenementJeu.PliPose e -> "PLI " + e.joueur() + " pose " + e.nbCartes()
                    + " carte(s), reste " + e.cartesRestantes();
            case EvenementJeu.Accusation e -> "ACCUSATION " + e.accusateur() + " -> " + e.accuse()
                    + (e.obligatoire() ? " (obligatoire)" : "");
            case EvenementJeu.PliRevele e -> "REVELATION " + e.auteur() + " " + e.cartes()
                    + (e.honnete() ? " honnête" : " mensonge");
            case EvenementJeu.TirBarillet e -> "TIR " + e.joueur() + " n°" + e.numeroTir()
                    + (e.mortel() ? " PAN" : " CLIC");
            case EvenementJeu.PartieTerminee e -> "FIN " + e.joueur()
                    + (e.victoire() ? " gagne" : " perd");
        };
    }
}
