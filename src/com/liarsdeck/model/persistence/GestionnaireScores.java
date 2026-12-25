package com.liarsdeck.model.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Patron Singleton : seul point d'accès au fichier des scores. */
public final class GestionnaireScores {

    private static final String ENTETE = "player,wins,games_played";
    private static final GestionnaireScores INSTANCE = new GestionnaireScores();

    private Path fichier = Path.of("data", "scores.csv");

    private GestionnaireScores() {
    }

    /** @return l'instance unique */
    public static GestionnaireScores getInstance() {
        return INSTANCE;
    }

    /** Change le fichier utilisé, par exemple pour les tests. */
    public void setFichier(Path fichier) {
        this.fichier = fichier;
    }

    /** Ajoute le résultat d'une partie au total du joueur. */
    public void enregistrerPartie(String pseudo, boolean victoire) throws IOException {
        List<Score> scores = new ArrayList<>(chargerClassement());
        Score ancien = scores.stream().filter(s -> s.pseudo().equals(pseudo)).findFirst()
                .orElse(new Score(pseudo, 0, 0));
        scores.remove(ancien);
        scores.add(new Score(pseudo, ancien.victoires() + (victoire ? 1 : 0),
                ancien.partiesJouees() + 1));

        List<String> lignes = new ArrayList<>(List.of(ENTETE));
        scores.forEach(s -> lignes.add(
                s.pseudo() + "," + s.victoires() + "," + s.partiesJouees()));
        Files.createDirectories(fichier.toAbsolutePath().getParent());
        Files.write(fichier, lignes);
    }

    /**
     * @return les scores, du plus grand nombre de victoires au plus petit ;
     *         les lignes illisibles du fichier sont ignorées
     */
    public List<Score> chargerClassement() throws IOException {
        if (!Files.exists(fichier)) {
            return List.of();
        }
        List<Score> scores = new ArrayList<>();
        for (String ligne : Files.readAllLines(fichier)) {
            String[] champs = ligne.split(",");
            if (champs.length != 3 || ligne.equals(ENTETE)) {
                continue;
            }
            try {
                scores.add(new Score(champs[0],
                        Integer.parseInt(champs[1].trim()), Integer.parseInt(champs[2].trim())));
            } catch (NumberFormatException e) {
                // Ligne abîmée : on l'ignore pour ne pas bloquer le jeu.
            }
        }
        scores.sort(Comparator.comparingInt(Score::victoires).reversed()
                .thenComparingInt(Score::partiesJouees));
        return scores;
    }
}
