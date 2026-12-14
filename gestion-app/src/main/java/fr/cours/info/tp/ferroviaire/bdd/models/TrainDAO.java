package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant un train et ses wagons.
 */
@Entity(name = "train")
public class TrainDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String matricule;

    @Column(name = "type_train", nullable = false)
    private String type;

    @Column(name = "vitesse_max", nullable = false)
    private int vitesseMax;

    @OneToMany(mappedBy = "train", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WagonDAO> wagons = new ArrayList<>();

    /**
     * Constructeur requis par JPA.
     */
    public TrainDAO() {
    }

    /**
     * Crée un train persistable.
     *
     * @param matricule  matricule unique
     * @param type       type de train (TER ou TGV)
     * @param vitesseMax vitesse maximale
     */
    public TrainDAO(String matricule, String type, int vitesseMax) {
        this.matricule = matricule;
        this.type = type;
        this.vitesseMax = vitesseMax;
    }

    /**
     * Ajoute un wagon au train en maintenant la relation bidirectionnelle.
     *
     * @param wagon wagon à ajouter
     */
    public void ajouterWagon(WagonDAO wagon) {
        wagon.setTrain(this);
        wagons.add(wagon);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getVitesseMax() {
        return vitesseMax;
    }

    public void setVitesseMax(int vitesseMax) {
        this.vitesseMax = vitesseMax;
    }

    public List<WagonDAO> getWagons() {
        return wagons;
    }

    public void setWagons(List<WagonDAO> wagons) {
        this.wagons = wagons;
    }
}
