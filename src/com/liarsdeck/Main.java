package com.liarsdeck;

import com.liarsdeck.controller.ControleurJeu;
import com.liarsdeck.model.persistence.JournalFichier;
import com.liarsdeck.view.VueConsole;
import java.nio.file.Path;
import java.util.Random;

/** Point d'entrée : assemble la vue, le journal et le contrôleur. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new ControleurJeu(
                new VueConsole(System.in, System.out),
                new JournalFichier(Path.of("data", "historique.txt")),
                new Random()).lancer();
    }
}
