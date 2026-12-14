package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository Spring Data des trains.
 */
@Repository
public interface TrainRepository extends CrudRepository<TrainDAO, Long> {

    /**
     * Recherche un train par son matricule.
     *
     * @param matricule matricule du train
     * @return le train si il existe
     */
    Optional<TrainDAO> findByMatricule(String matricule);
}
