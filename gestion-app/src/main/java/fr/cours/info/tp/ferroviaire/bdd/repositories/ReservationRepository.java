package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository Spring Data des réservations.
 */
@Repository
public interface ReservationRepository extends CrudRepository<ReservationDAO, Long> {

    /**
     * Recherche les réservations d'un trajet.
     *
     * @param trajetId identifiant du trajet
     * @return les réservations du trajet
     */
    List<ReservationDAO> findByTrajetId(Long trajetId);

    /**
     * Indique si au moins une réservation existe pour un trajet.
     *
     * @param trajetId identifiant du trajet
     * @return vrai si le trajet a des réservations
     */
    boolean existsByTrajetId(Long trajetId);
}
