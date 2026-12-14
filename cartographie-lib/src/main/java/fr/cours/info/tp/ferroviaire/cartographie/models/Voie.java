package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente une voie ferrée d'un chemin de fer.
 *
 * <p>Une voie est parcourue dans un sens unique et possède une vitesse
 * maximale. Des aiguillages permettent de passer d'une voie à une autre.</p>
 */
public class Voie {

    private final int numero;
    private final int vitesseMax;
    private final boolean sensUnique;
    private final List<Aiguillage> aiguillages = new ArrayList<>();

    /**
     * Crée une voie.
     *
     * @param numero     numéro de la voie, strictement positif
     * @param vitesseMax vitesse maximale en km/h, strictement positive
     * @param sensUnique indique si la voie est à sens unique
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public Voie(int numero, int vitesseMax, boolean sensUnique) {
        if (numero < 1) {
            throw new IllegalArgumentException("Le numéro de voie doit être positif");
        }
        if (vitesseMax < 1) {
            throw new IllegalArgumentException("La vitesse maximale doit être positive");
        }
        this.numero = numero;
        this.vitesseMax = vitesseMax;
        this.sensUnique = sensUnique;
    }

    /**
     * Retourne le numéro de la voie.
     *
     * @return le numéro
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Retourne la vitesse maximale autorisée.
     *
     * @return la vitesse en km/h
     */
    public int getVitesseMax() {
        return vitesseMax;
    }

    /**
     * Indique si la voie est à sens unique.
     *
     * @return {@code true} si la voie est à sens unique
     */
    public boolean isSensUnique() {
        return sensUnique;
    }

    /**
     * Retourne une vue non modifiable des aiguillages de la voie.
     *
     * @return les aiguillages
     */
    public List<Aiguillage> getAiguillages() {
        return Collections.unmodifiableList(aiguillages);
    }

    /**
     * Ajoute un aiguillage à la voie.
     *
     * @param aiguillage aiguillage à ajouter, non nul
     */
    public void ajouterAiguillage(Aiguillage aiguillage) {
        if (aiguillage == null) {
            throw new IllegalArgumentException("L'aiguillage est obligatoire");
        }
        aiguillages.add(aiguillage);
    }

    @Override
    public String toString() {
        return "Voie " + numero + " (" + vitesseMax + " km/h)";
    }
}
