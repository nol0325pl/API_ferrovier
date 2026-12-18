package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository Spring Data des trajets.
 */
@Repository
public interface TrajetRepository extends CrudRepository<TrajetDAO, Long> {

    /**
     * Recherche les trajets utilisant un train.
     *
     * @param trainMatricule matricule du train
     * @return les trajets du train
     */
    List<TrajetDAO> findByTrainMatricule(String trainMatricule);
}
