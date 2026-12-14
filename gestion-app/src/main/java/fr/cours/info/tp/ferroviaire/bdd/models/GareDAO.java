package fr.cours.info.tp.ferroviaire.bdd.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Entité JPA représentant une gare en base de données.
 */
@Entity(name = "gare")
public class GareDAO {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(name = "nombre_quais", nullable = false)
    private int nombreQuais;

    /**
     * Constructeur requis par JPA.
     */
    public GareDAO() {
    }

    /**
     * Crée une gare persistable.
     *
     * @param nom         nom de la gare
     * @param nombreQuais nombre de quais
     */
    public GareDAO(String nom, int nombreQuais) {
        this.nom = nom;
        this.nombreQuais = nombreQuais;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public int getNombreQuais() {
        return nombreQuais;
    }

    public void setNombreQuais(int nombreQuais) {
        this.nombreQuais = nombreQuais;
    }
}
