package fr.cours.info.tp.ferroviaire.cartographie.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente une gare du réseau ferroviaire.
 *
 * <p>Une gare possède un nom, un nombre de quais et les chemins de fer qui
 * partent de cette gare.</p>
 */
public class Gare {

    private String nom;
    private int nombreQuais;
    private final List<CheminDeFer> chemins = new ArrayList<>();

    /**
     * Crée une gare.
     *
     * @param nom         nom de la gare, non vide
     * @param nombreQuais nombre de quais, strictement positif
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public Gare(String nom, int nombreQuais) {
        setNom(nom);
        setNombreQuais(nombreQuais);
    }

    /**
     * Retourne le nom de la gare.
     *
     * @return le nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Modifie le nom de la gare.
     *
     * @param nom nouveau nom, non vide
     * @throws IllegalArgumentException si le nom est vide
     */
    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la gare est obligatoire");
        }
        this.nom = nom;
    }

    /**
     * Retourne le nombre de quais.
     *
     * @return le nombre de quais
     */
    public int getNombreQuais() {
        return nombreQuais;
    }

    /**
     * Modifie le nombre de quais.
     *
     * @param nombreQuais nombre de quais, strictement positif
     * @throws IllegalArgumentException si la valeur est inférieure à 1
     */
    public void setNombreQuais(int nombreQuais) {
        if (nombreQuais < 1) {
            throw new IllegalArgumentException("Une gare doit avoir au moins un quai");
        }
        this.nombreQuais = nombreQuais;
    }

    /**
     * Retourne une vue non modifiable des chemins partant de la gare.
     *
     * @return les chemins de fer
     */
    public List<CheminDeFer> getChemins() {
        return Collections.unmodifiableList(chemins);
    }

    /**
     * Associe un chemin de fer à la gare.
     *
     * @param chemin chemin à associer, non nul
     */
    public void ajouterChemin(CheminDeFer chemin) {
        if (chemin == null) {
            throw new IllegalArgumentException("Le chemin de fer est obligatoire");
        }
        chemins.add(chemin);
    }

    @Override
    public String toString() {
        return nom + " (" + nombreQuais + " quai(s))";
    }
}
