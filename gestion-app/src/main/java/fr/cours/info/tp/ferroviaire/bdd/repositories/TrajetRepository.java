package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository Spring Data des trajets.
 */
@Repository
public interface TrajetRepository extends CrudRepository<TrajetDAO, Long> {
}
