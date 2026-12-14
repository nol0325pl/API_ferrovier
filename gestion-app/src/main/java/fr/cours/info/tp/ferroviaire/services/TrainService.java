package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Service de gestion des trains.
 */
@Service
public class TrainService {

    private final TrainRepository repository;

    /**
     * Construit le service.
     *
     * @param repository repository des trains
     */
    @Autowired
    public TrainService(TrainRepository repository) {
        this.repository = repository;
    }

    /**
     * Crée un train TER avec un matricule et sans wagon.
     *
     * @param matricule matricule du train
     * @return le train créé
     */
    @Transactional
    public Train creer(String matricule) {
        if (matricule == null || matricule.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le matricule est obligatoire");
        }
        if (repository.findByMatricule(matricule).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce matricule existe déjà");
        }
        TrainDAO saved = repository.save(new TrainDAO(matricule, "TER", 160));
        return DtoMapper.versDto(saved);
    }

    /**
     * Enregistre un train complet avec ses wagons.
     *
     * @param train données du train
     * @return le train enregistré
     */
    @Transactional
    public Train enregistrer(Train train) {
        if (train == null || train.getMatricule() == null || train.getMatricule().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le matricule est obligatoire");
        }
        if (repository.findByMatricule(train.getMatricule()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce matricule existe déjà");
        }
        if (train.getType() == null || (!"TER".equals(train.getType()) && !"TGV".equals(train.getType()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le type doit être TER ou TGV");
        }
        if (train.getVitesseMax() == null || train.getVitesseMax() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La vitesse maximale doit être positive");
        }
        TrainDAO saved = repository.save(DtoMapper.versDao(train));
        return DtoMapper.versDto(saved);
    }

    /**
     * Recherche un train par son matricule.
     *
     * @param matricule matricule du train
     * @return le train
     * @throws ResponseStatusException si le train est introuvable
     */
    @Transactional(readOnly = true)
    public Train rechercher(String matricule) {
        return repository.findByMatricule(matricule)
                .map(DtoMapper::versDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));
    }

    /**
     * Liste les trains.
     *
     * @return les trains
     */
    @Transactional(readOnly = true)
    public List<Train> lister() {
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(DtoMapper::versDto)
                .toList();
    }

    /**
     * Ajoute un wagon à un train existant.
     *
     * @param matricule matricule du train
     * @param wagon     wagon à ajouter
     * @return le train mis à jour
     */
    @Transactional
    public Train ajouterWagon(String matricule, Wagon wagon) {
        TrainDAO dao = repository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));
        dao.ajouterWagon(DtoMapper.versDao(wagon));
        return DtoMapper.versDto(repository.save(dao));
    }
}
