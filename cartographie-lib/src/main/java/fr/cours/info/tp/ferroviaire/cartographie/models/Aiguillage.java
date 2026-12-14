package fr.cours.info.tp.ferroviaire.cartographie.models;

/**
 * Représente un aiguillage permettant à un train de changer de voie.
 */
public class Aiguillage {

    private final Voie voieEntree;
    private final Voie voieSortie;

    /**
     * Crée un aiguillage entre deux voies.
     *
     * @param voieEntree voie d'entrée, non nulle
     * @param voieSortie voie de sortie, non nulle
     * @throws IllegalArgumentException si une voie est nulle
     */
    public Aiguillage(Voie voieEntree, Voie voieSortie) {
        if (voieEntree == null || voieSortie == null) {
            throw new IllegalArgumentException("Les deux voies sont obligatoires");
        }
        this.voieEntree = voieEntree;
        this.voieSortie = voieSortie;
    }

    /**
     * Retourne la voie d'entrée.
     *
     * @return la voie d'entrée
     */
    public Voie getVoieEntree() {
        return voieEntree;
    }

    /**
     * Retourne la voie de sortie.
     *
     * @return la voie de sortie
     */
    public Voie getVoieSortie() {
        return voieSortie;
    }
}
