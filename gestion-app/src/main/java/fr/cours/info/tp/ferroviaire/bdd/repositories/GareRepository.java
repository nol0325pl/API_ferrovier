package fr.cours.info.tp.ferroviaire.bdd.repositories;

import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository Spring Data des gares.
 */
@Repository
public interface GareRepository extends CrudRepository<GareDAO, Long> {

    /**
     * Recherche une gare par son nom, sans tenir compte de la casse.
     *
     * @param nom nom de la gare
     * @return la gare si elle existe
     */
    Optional<GareDAO> findByNomIgnoreCase(String nom);
}
