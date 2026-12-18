package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import org.openapitools.model.Arret;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Service de gestion des trajets.
 */
@Service
public class TrajetService {

    private final TrajetRepository repository;
    private final TrainRepository trainRepository;
    private final ReservationRepository reservationRepository;

    /**
     * Construit le service.
     *
     * @param repository            repository des trajets
     * @param trainRepository       repository des trains
     * @param reservationRepository repository des réservations
     */
    @Autowired
    public TrajetService(TrajetRepository repository, TrainRepository trainRepository,
                         ReservationRepository reservationRepository) {
        this.repository = repository;
        this.trainRepository = trainRepository;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Crée un trajet et calcule sa durée à partir des dates de ses arrêts.
     *
     * @param trajet données du trajet
     * @return le trajet créé
     * @throws ResponseStatusException si les données sont invalides
     */
    @Transactional
    public Trajet creer(Trajet trajet) {
        if (trajet == null || trajet.getTrainMatricule() == null || trajet.getTrainMatricule().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le matricule du train est obligatoire");
        }
        if (trajet.getArrets() == null || trajet.getArrets().size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un trajet doit avoir au moins deux arrêts");
        }
        if (trainRepository.findByMatricule(trajet.getTrainMatricule()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le train du trajet est inconnu");
        }
        validerArrets(trajet.getArrets());
        if (trajet.getDureeMinutes() == null || trajet.getDureeMinutes() <= 0) {
            trajet.setDureeMinutes(calculerDuree(trajet.getArrets()));
        }
        TrajetDAO saved = repository.save(DtoMapper.versDao(trajet));
        return DtoMapper.versDto(saved);
    }

    /**
     * Liste les trajets.
     *
     * @return les trajets
     */
    @Transactional(readOnly = true)
    public List<Trajet> lister() {
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(DtoMapper::versDto)
                .toList();
    }

    /**
     * Recherche les trajets passant par une gare de départ puis une gare d'arrivée.
     *
     * @param depart  gare de départ
     * @param arrivee gare d'arrivée
     * @return les trajets correspondants
     */
    @Transactional(readOnly = true)
    public List<Trajet> rechercher(String depart, String arrivee) {
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .filter(trajet -> {
                    int departIndex = indexOf(trajet, depart);
                    int arriveeIndex = indexOf(trajet, arrivee);
                    return departIndex >= 0 && arriveeIndex >= 0 && departIndex < arriveeIndex;
                })
                .map(DtoMapper::versDto)
                .toList();
    }

    /**
     * Recherche un trajet par son identifiant.
     *
     * @param id identifiant
     * @return le trajet
     * @throws ResponseStatusException si le trajet est introuvable
     */
    @Transactional(readOnly = true)
    public Trajet trouver(Long id) {
        return repository.findById(id)
                .map(DtoMapper::versDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trajet introuvable"));
    }

    /**
     * Supprime un trajet qui n'a aucune réservation.
     *
     * @param id identifiant du trajet
     * @throws ResponseStatusException si le trajet est introuvable ou réservé
     */
    @Transactional
    public void supprimer(Long id) {
        TrajetDAO dao = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trajet introuvable"));
        if (reservationRepository.existsByTrajetId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Des réservations existent pour ce trajet, annulez-les d'abord");
        }
        repository.delete(dao);
    }

    private void validerArrets(List<Arret> arrets) {
        for (int index = 0; index < arrets.size(); index++) {
            Arret arret = arrets.get(index);
            if (arret == null || arret.getGare() == null || arret.getGare().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La gare de l'arrêt " + (index + 1) + " est obligatoire");
            }
            if (arret.getQuai() == null || arret.getQuai() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Le quai de l'arrêt " + (index + 1) + " doit être positif");
            }
            if (arret.getDateHeure() == null || arret.getDateHeure().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La date de l'arrêt " + (index + 1) + " est obligatoire");
            }
            try {
                LocalDateTime.parse(arret.getDateHeure());
            } catch (DateTimeParseException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La date de l'arrêt " + (index + 1) + " doit être au format ISO-8601");
            }
        }
    }

    private int calculerDuree(List<Arret> arrets) {
        try {
            LocalDateTime debut = LocalDateTime.parse(arrets.get(0).getDateHeure());
            LocalDateTime fin = LocalDateTime.parse(arrets.get(arrets.size() - 1).getDateHeure());
            return (int) Math.max(0, Duration.between(debut, fin).toMinutes());
        } catch (DateTimeParseException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Les dates des arrêts doivent être au format ISO-8601");
        }
    }

    private int indexOf(TrajetDAO trajet, String gare) {
        if (gare == null) {
            return -1;
        }
        List<fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO> arrets = trajet.getArrets();
        for (int index = 0; index < arrets.size(); index++) {
            if (arrets.get(index).getGare().equalsIgnoreCase(gare)) {
                return index;
            }
        }
        return -1;
    }
}
