package com.liarsdeck.model.persistence;

/** Patron Singleton : paramètres de l'application, gardés en mémoire. */
public final class ConfigurationJeu {

    /** Délai d'affichage maximal, en millisecondes. */
    public static final int DELAI_MAX_MS = 5000;

    private static final ConfigurationJeu INSTANCE = new ConfigurationJeu();

    private String pseudo = "Player";
    private int delaiMs = 1000;

    private ConfigurationJeu() {
    }

    /** @return l'instance unique */
    public static ConfigurationJeu getInstance() {
        return INSTANCE;
    }

    /** @return le pseudo du joueur humain */
    public String getPseudo() {
        return pseudo;
    }

    /**
     * @param pseudo de 1 à 15 lettres, chiffres, tirets ou « _ » (donc sans danger pour le CSV)
     * @throws IllegalArgumentException si le format est invalide
     */
    public void setPseudo(String pseudo) {
        if (!pseudo.matches("[\\p{L}\\p{N}_-]{1,15}")) {
            throw new IllegalArgumentException(
                    "The name must have 1 to 15 letters, digits, - or _");
        }
        this.pseudo = pseudo;
    }

    /** @return le délai d'affichage en millisecondes */
    public int getDelaiMs() {
        return delaiMs;
    }

    /** @throws IllegalArgumentException si le délai n'est pas entre 0 et {@value #DELAI_MAX_MS} */
    public void setDelaiMs(int delaiMs) {
        if (delaiMs < 0 || delaiMs > DELAI_MAX_MS) {
            throw new IllegalArgumentException("The delay must be between 0 and " + DELAI_MAX_MS + " ms");
        }
        this.delaiMs = delaiMs;
    }
}
