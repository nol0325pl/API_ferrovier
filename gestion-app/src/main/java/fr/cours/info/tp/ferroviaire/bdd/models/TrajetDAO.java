package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant un trajet et ses arrêts ordonnés.
 */
@Entity(name = "trajet")
public class TrajetDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "train_matricule", nullable = false)
    private String trainMatricule;

    @Column(name = "duree_minutes", nullable = false)
    private int dureeMinutes;

    @Column(name = "distance_km", nullable = false)
    private double distanceKm;

    @OneToMany(mappedBy = "trajet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateHeure ASC")
    private List<ArretDAO> arrets = new ArrayList<>();

    /**
     * Constructeur requis par JPA.
     */
    public TrajetDAO() {
    }

    /**
     * Crée un trajet persistable.
     *
     * @param trainMatricule matricule du train
     * @param dureeMinutes   durée en minutes
     * @param distanceKm     distance en kilomètres
     */
    public TrajetDAO(String trainMatricule, int dureeMinutes, double distanceKm) {
        this.trainMatricule = trainMatricule;
        this.dureeMinutes = dureeMinutes;
        this.distanceKm = distanceKm;
    }

    /**
     * Ajoute un arrêt au trajet en maintenant la relation bidirectionnelle.
     *
     * @param arret arrêt à ajouter
     */
    public void ajouterArret(ArretDAO arret) {
        arret.setTrajet(this);
        arrets.add(arret);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrainMatricule() {
        return trainMatricule;
    }

    public void setTrainMatricule(String trainMatricule) {
        this.trainMatricule = trainMatricule;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public List<ArretDAO> getArrets() {
        return arrets;
    }

    public void setArrets(List<ArretDAO> arrets) {
        this.arrets = arrets;
    }
}
