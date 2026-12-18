package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

/**
 * Service de gestion des trains et de leurs wagons.
 */
@Service
public class TrainService {

    private final TrainRepository repository;
    private final TrajetRepository trajetRepository;

    /**
     * Construit le service.
     *
     * @param repository       repository des trains
     * @param trajetRepository repository des trajets
     */
    @Autowired
    public TrainService(TrainRepository repository, TrajetRepository trajetRepository) {
        this.repository = repository;
        this.trajetRepository = trajetRepository;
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
        validerCaracteristiques(train);
        validerWagons(train.getWagons());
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
     * Modifie le type, la vitesse maximale et la liste complète des wagons
     * d'un train existant.
     *
     * <p>Le matricule n'est pas modifiable : s'il est fourni dans le corps de
     * la requête, il doit être identique à celui du chemin. Le champ
     * {@code wagons} remplace intégralement les wagons existants ; une liste
     * vide retire donc tous les wagons.</p>
     *
     * @param matricule matricule du train
     * @param train     nouvelles données
     * @return le train modifié
     * @throws ResponseStatusException si le train est introuvable ou si les
     *                                  données sont invalides
     */
    @Transactional
    public Train modifier(String matricule, Train train) {
        TrainDAO dao = repository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));
        if (train == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le train est obligatoire");
        }
        if (train.getMatricule() != null && !train.getMatricule().equals(matricule)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le matricule d'un train n'est pas modifiable");
        }
        validerCaracteristiques(train);
        validerWagons(train.getWagons());
        dao.setType(train.getType());
        dao.setVitesseMax(train.getVitesseMax());
        dao.getWagons().clear();
        if (train.getWagons() != null) {
            train.getWagons().forEach(wagon -> dao.ajouterWagon(DtoMapper.versDao(wagon)));
        }
        return DtoMapper.versDto(repository.save(dao));
    }

    /**
     * Ajoute un wagon à un train existant.
     *
     * @param matricule matricule du train
     * @param wagon     wagon à ajouter
     * @return le train mis à jour
     * @throws ResponseStatusException si le train est introuvable, si le wagon
     *                                  est invalide ou si son numéro est déjà pris
     */
    @Transactional
    public Train ajouterWagon(String matricule, Wagon wagon) {
        TrainDAO dao = repository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));
        validerWagon(wagon);
        boolean numeroDejaPris = dao.getWagons().stream()
                .anyMatch(existant -> existant.getNumero() == wagon.getNumero());
        if (numeroDejaPris) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un wagon porte déjà ce numéro dans ce train");
        }
        dao.ajouterWagon(DtoMapper.versDao(wagon));
        return DtoMapper.versDto(repository.save(dao));
    }

    /**
     * Retire un wagon d'un train existant.
     *
     * @param matricule matricule du train
     * @param numero    numéro du wagon à retirer
     * @return le train mis à jour
     * @throws ResponseStatusException si le train ou le wagon est introuvable
     */
    @Transactional
    public Train retirerWagon(String matricule, int numero) {
        TrainDAO dao = repository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));
        boolean retire = dao.getWagons().removeIf(wagon -> wagon.getNumero() == numero);
        if (!retire) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Wagon introuvable");
        }
        return DtoMapper.versDto(repository.save(dao));
    }

    /**
     * Supprime un train qui n'est utilisé par aucun trajet.
     *
     * @param matricule matricule du train
     * @throws ResponseStatusException si le train est introuvable ou utilisé
     */
    @Transactional
    public void supprimer(String matricule) {
        TrainDAO dao = repository.findByMatricule(matricule)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));
        if (!trajetRepository.findByTrainMatricule(matricule).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un trajet utilise ce train");
        }
        repository.delete(dao);
    }

    private void validerCaracteristiques(Train train) {
        if (train.getType() == null || (!"TER".equals(train.getType()) && !"TGV".equals(train.getType()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le type doit être TER ou TGV");
        }
        if (train.getVitesseMax() == null || train.getVitesseMax() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La vitesse maximale doit être positive");
        }
    }

    private void validerWagons(List<Wagon> wagons) {
        if (wagons == null) {
            return;
        }
        Set<Integer> numeros = new HashSet<>();
        for (Wagon wagon : wagons) {
            validerWagon(wagon);
            if (!numeros.add(wagon.getNumero())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Le numéro de wagon " + wagon.getNumero() + " est utilisé plusieurs fois");
            }
        }
    }

    private void validerWagon(Wagon wagon) {
        if (wagon == null || wagon.getNumero() == null || wagon.getNumero() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le numéro de wagon doit être positif");
        }
        if (wagon.getPlacesFenetre() == null || wagon.getPlacesFenetre() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nombre de places fenêtre doit être positif ou nul");
        }
        if (wagon.getPlacesCouloir() == null || wagon.getPlacesCouloir() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le nombre de places couloir doit être positif ou nul");
        }
    }
}
