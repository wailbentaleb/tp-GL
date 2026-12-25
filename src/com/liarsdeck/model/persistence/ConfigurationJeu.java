package com.liarsdeck.model.persistence;

/** Patron Singleton : paramètres de l'application, gardés en mémoire. */
public final class ConfigurationJeu {

    public static final int DELAI_MAX_MS = 5000;

    private static final ConfigurationJeu INSTANCE = new ConfigurationJeu();

    private String pseudo = "Joueur";
    private int delaiMs = 1000;

    private ConfigurationJeu() {
    }

    public static ConfigurationJeu getInstance() {
        return INSTANCE;
    }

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
                    "Le pseudo doit contenir de 1 à 15 lettres, chiffres, - ou _");
        }
        this.pseudo = pseudo;
    }

    public int getDelaiMs() {
        return delaiMs;
    }

    /** @throws IllegalArgumentException si le délai n'est pas entre 0 et {@value #DELAI_MAX_MS} */
    public void setDelaiMs(int delaiMs) {
        if (delaiMs < 0 || delaiMs > DELAI_MAX_MS) {
            throw new IllegalArgumentException("Le délai doit être entre 0 et " + DELAI_MAX_MS + " ms");
        }
        this.delaiMs = delaiMs;
    }
}
