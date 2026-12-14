package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Entité JPA représentant une réservation sur une section de trajet.
 */
@Entity(name = "reservation")
public class ReservationDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String usager;

    @Column(name = "trajet_id", nullable = false)
    private Long trajetId;

    @Column(name = "gare_depart", nullable = false)
    private String gareDepart;

    @Column(name = "gare_arrivee", nullable = false)
    private String gareArrivee;

    @Column(name = "date_heure", nullable = false)
    private String dateHeure;

    @Column(name = "places_fenetre", nullable = false)
    private int placesFenetre;

    @Column(name = "places_couloir", nullable = false)
    private int placesCouloir;

    /**
     * Constructeur requis par JPA.
     */
    public ReservationDAO() {
    }

    /**
     * Crée une réservation persistable.
     *
     * @param usager        nom de l'usager
     * @param trajetId      identifiant du trajet
     * @param gareDepart    gare de montée
     * @param gareArrivee   gare de descente
     * @param dateHeure     date et heure ISO-8601
     * @param placesFenetre nombre de places fenêtre
     * @param placesCouloir nombre de places couloir
     */
    public ReservationDAO(String usager, Long trajetId, String gareDepart, String gareArrivee,
                          String dateHeure, int placesFenetre, int placesCouloir) {
        this.usager = usager;
        this.trajetId = trajetId;
        this.gareDepart = gareDepart;
        this.gareArrivee = gareArrivee;
        this.dateHeure = dateHeure;
        this.placesFenetre = placesFenetre;
        this.placesCouloir = placesCouloir;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsager() {
        return usager;
    }

    public void setUsager(String usager) {
        this.usager = usager;
    }

    public Long getTrajetId() {
        return trajetId;
    }

    public void setTrajetId(Long trajetId) {
        this.trajetId = trajetId;
    }

    public String getGareDepart() {
        return gareDepart;
    }

    public void setGareDepart(String gareDepart) {
        this.gareDepart = gareDepart;
    }

    public String getGareArrivee() {
        return gareArrivee;
    }

    public void setGareArrivee(String gareArrivee) {
        this.gareArrivee = gareArrivee;
    }

    public String getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(String dateHeure) {
        this.dateHeure = dateHeure;
    }

    public int getPlacesFenetre() {
        return placesFenetre;
    }

    public void setPlacesFenetre(int placesFenetre) {
        this.placesFenetre = placesFenetre;
    }

    public int getPlacesCouloir() {
        return placesCouloir;
    }

    public void setPlacesCouloir(int placesCouloir) {
        this.placesCouloir = placesCouloir;
    }
}
