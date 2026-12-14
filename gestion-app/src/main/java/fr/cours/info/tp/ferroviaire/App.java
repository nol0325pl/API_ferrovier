package fr.cours.info.tp.ferroviaire;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application de gestion.
 */
@SpringBootApplication(scanBasePackages = "fr.cours.info.tp.ferroviaire")
public class App {

    /**
     * Démarre l'application Spring Boot.
     *
     * @param args arguments de ligne de commande
     */
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }
}
