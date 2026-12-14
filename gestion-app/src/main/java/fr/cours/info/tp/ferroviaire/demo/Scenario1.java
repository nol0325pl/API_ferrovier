package fr.cours.info.tp.ferroviaire.demo;

import fr.cours.info.tp.ferroviaire.cartographie.models.CheminDeFer;
import fr.cours.info.tp.ferroviaire.cartographie.models.Gare;
import fr.cours.info.tp.ferroviaire.cartographie.models.ReseauFerroviaire;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scénario 1 du sujet : construction d'un réseau avec une gare à un quai et
 * deux chemins de fer, l'un à une voie, l'autre à deux voies.
 *
 * <p>Ce programme illustre l'utilisation de la bibliothèque
 * {@code cartographie-lib} depuis l'application de gestion. Il se lance
 * directement depuis IntelliJ IDEA, en exécutant la méthode {@code main}.</p>
 */
public final class Scenario1 {

    private static final Logger LOGGER = LoggerFactory.getLogger(Scenario1.class);

    private Scenario1() {
    }

    /**
     * Construit un petit réseau et journalise son contenu.
     *
     * @param args arguments de ligne de commande, ignorés
     */
    public static void main(String[] args) {
        ReseauFerroviaire reseau = new ReseauFerroviaire();

        Gare gareA = new Gare("Gare A", 1);
        Gare gareB = new Gare("Gare B", 1);
        Gare gareC = new Gare("Gare C", 2);
        reseau.ajouterGare(gareA);
        reseau.ajouterGare(gareB);
        reseau.ajouterGare(gareC);

        CheminDeFer cheminDirect = reseau.relier(gareA, gareB, 12.5, 1);
        CheminDeFer cheminViaC = reseau.relier(gareA, gareC, 30.0, 2);

        LOGGER.info("Gares du réseau : {}", reseau.getGares());
        LOGGER.info("Chemin direct : {}", cheminDirect);
        LOGGER.info("Chemin par C : {}", cheminViaC);
    }
}
