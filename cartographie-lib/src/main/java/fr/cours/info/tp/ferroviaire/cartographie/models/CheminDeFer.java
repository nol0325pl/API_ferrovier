package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente un chemin de fer reliant deux gares.
 *
 * <p>Un chemin de fer possède une distance et une ou plusieurs voies.</p>
 */
public class CheminDeFer {

    private final Gare gareDepart;
    private final Gare gareArrivee;
    private final double distance;
    private final List<Voie> voies = new ArrayList<>();

    /**
     * Crée un chemin de fer.
     *
     * @param gareDepart  gare de départ, non nulle
     * @param gareArrivee gare d'arrivée, non nulle
     * @param distance    distance en kilomètres, positive ou nulle
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public CheminDeFer(Gare gareDepart, Gare gareArrivee, double distance) {
        if (gareDepart == null || gareArrivee == null) {
            throw new IllegalArgumentException("Les gares de départ et d'arrivée sont obligatoires");
        }
        if (distance < 0) {
            throw new IllegalArgumentException("La distance ne peut pas être négative");
        }
        this.gareDepart = gareDepart;
        this.gareArrivee = gareArrivee;
        this.distance = distance;
    }

    /**
     * Retourne la gare de départ.
     *
     * @return la gare de départ
     */
    public Gare getGareDepart() {
        return gareDepart;
    }

    /**
     * Retourne la gare d'arrivée.
     *
     * @return la gare d'arrivée
     */
    public Gare getGareArrivee() {
        return gareArrivee;
    }

    /**
     * Retourne la distance du chemin.
     *
     * @return la distance en kilomètres
     */
    public double getDistance() {
        return distance;
    }

    /**
     * Retourne une vue non modifiable des voies.
     *
     * @return les voies du chemin
     */
    public List<Voie> getVoies() {
        return Collections.unmodifiableList(voies);
    }

    /**
     * Ajoute une voie au chemin de fer.
     *
     * @param voie voie à ajouter, non nulle
     */
    public void ajouterVoie(Voie voie) {
        if (voie == null) {
            throw new IllegalArgumentException("La voie est obligatoire");
        }
        voies.add(voie);
    }

    @Override
    public String toString() {
        return gareDepart.getNom() + " -> " + gareArrivee.getNom()
                + " (" + distance + " km, " + voies.size() + " voie(s))";
    }
}
