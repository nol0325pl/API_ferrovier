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
 * Entité JPA représentant un wagon d'un train.
 */
@Entity(name = "wagon")
public class WagonDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int numero;

    @Column(name = "places_fenetre", nullable = false)
    private int placesFenetre;

    @Column(name = "places_couloir", nullable = false)
    private int placesCouloir;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "train_id", nullable = false)
    private TrainDAO train;

    /**
     * Constructeur requis par JPA.
     */
    public WagonDAO() {
    }

    /**
     * Crée un wagon.
     *
     * @param numero        numéro du wagon
     * @param placesFenetre places côté fenêtre
     * @param placesCouloir places côté couloir
     */
    public WagonDAO(int numero, int placesFenetre, int placesCouloir) {
        this.numero = numero;
        this.placesFenetre = placesFenetre;
        this.placesCouloir = placesCouloir;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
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

    public TrainDAO getTrain() {
        return train;
    }

    public void setTrain(TrainDAO train) {
        this.train = train;
    }
}
