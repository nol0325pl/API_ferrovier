package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Entité JPA représentant un arrêt d'un trajet.
 */
@Entity(name = "arret")
public class ArretDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String gare;

    @Column(nullable = false)
    private int quai;

    @Column(name = "date_heure", nullable = false)
    private String dateHeure;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trajet_id", nullable = false)
    private TrajetDAO trajet;

    /**
     * Constructeur requis par JPA.
     */
    public ArretDAO() {
    }

    /**
     * Crée un arrêt.
     *
     * @param gare      nom de la gare
     * @param quai      numéro de quai
     * @param dateHeure date et heure ISO-8601
     */
    public ArretDAO(String gare, int quai, String dateHeure) {
        this.gare = gare;
        this.quai = quai;
        this.dateHeure = dateHeure;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGare() {
        return gare;
    }

    public void setGare(String gare) {
        this.gare = gare;
    }

    public int getQuai() {
        return quai;
    }

    public void setQuai(int quai) {
        this.quai = quai;
    }

    public String getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(String dateHeure) {
        this.dateHeure = dateHeure;
    }

    public TrajetDAO getTrajet() {
        return trajet;
    }

    public void setTrajet(TrajetDAO trajet) {
        this.trajet = trajet;
    }
}
