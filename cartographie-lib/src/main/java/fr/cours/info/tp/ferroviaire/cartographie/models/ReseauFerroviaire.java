package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Représente le réseau ferroviaire complet : ses gares et ses chemins.
 *
 * <p>Cette classe constitue le point d'entrée de l'API de la bibliothèque de
 * cartographie. Elle garantit qu'un chemin ne relie que des gares enregistrées
 * et que les collections exposées ne peuvent pas être modifiées directement.</p>
 */
public class ReseauFerroviaire {

    private final List<Gare> gares = new ArrayList<>();
    private final List<CheminDeFer> chemins = new ArrayList<>();

    /**
     * Crée un réseau ferroviaire vide.
     */
    public ReseauFerroviaire() {
    }

    /**
     * Ajoute une gare au réseau.
     *
     * @param gare gare à ajouter, non nulle
     * @throws IllegalArgumentException si la gare est nulle ou si son nom existe déjà
     */
    public void ajouterGare(Gare gare) {
        if (gare == null) {
            throw new IllegalArgumentException("La gare est obligatoire");
        }
        if (rechercherGare(gare.getNom()).isPresent()) {
            throw new IllegalArgumentException("Une gare nommée " + gare.getNom() + " existe déjà");
        }
        gares.add(gare);
    }

    /**
     * Relie deux gares par un chemin de fer.
     *
     * @param gareDepart  gare de départ, déjà enregistrée
     * @param gareArrivee gare d'arrivée, déjà enregistrée
     * @param distance    distance en kilomètres
     * @param nombreVoies nombre de voies du chemin, strictement positif
     * @return le chemin de fer créé
     * @throws IllegalArgumentException si les gares ne sont pas enregistrées ou
     *                                  si le nombre de voies est invalide
     */
    public CheminDeFer relier(Gare gareDepart, Gare gareArrivee, double distance, int nombreVoies) {
        if (!gares.contains(gareDepart) || !gares.contains(gareArrivee)) {
            throw new IllegalArgumentException("Les deux gares doivent être enregistrées dans le réseau");
        }
        if (nombreVoies < 1) {
            throw new IllegalArgumentException("Un chemin de fer doit avoir au moins une voie");
        }

        CheminDeFer chemin = new CheminDeFer(gareDepart, gareArrivee, distance);
        for (int numero = 1; numero <= nombreVoies; numero++) {
            chemin.ajouterVoie(new Voie(numero, 160, true));
        }
        gareDepart.ajouterChemin(chemin);
        chemins.add(chemin);
        return chemin;
    }

    /**
     * Recherche une gare par son nom.
     *
     * @param nom nom recherché
     * @return la gare si elle existe
     */
    public Optional<Gare> rechercherGare(String nom) {
        if (nom == null) {
            return Optional.empty();
        }
        return gares.stream()
                .filter(gare -> gare.getNom().equalsIgnoreCase(nom))
                .findFirst();
    }

    /**
     * Retourne une vue non modifiable des gares.
     *
     * @return les gares du réseau
     */
    public List<Gare> getGares() {
        return Collections.unmodifiableList(gares);
    }

    /**
     * Retourne une vue non modifiable des chemins de fer.
     *
     * @return les chemins du réseau
     */
    public List<CheminDeFer> getChemins() {
        return Collections.unmodifiableList(chemins);
    }
}
