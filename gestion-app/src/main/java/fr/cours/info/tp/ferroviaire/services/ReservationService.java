package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import org.openapitools.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Service de gestion des réservations par section de trajet.
 */
@Service
public class ReservationService {

    private final ReservationRepository repository;
    private final TrajetRepository trajetRepository;
    private final TrainRepository trainRepository;

    /**
     * Construit le service.
     *
     * @param repository       repository des réservations
     * @param trajetRepository repository des trajets
     * @param trainRepository  repository des trains
     */
    @Autowired
    public ReservationService(ReservationRepository repository,
                              TrajetRepository trajetRepository,
                              TrainRepository trainRepository) {
        this.repository = repository;
        this.trajetRepository = trajetRepository;
        this.trainRepository = trainRepository;
    }

    /**
     * Réserve des places sur une section de trajet.
     *
     * <p>Deux réservations qui ne se chevauchent pas sur le trajet ne consomment
     * pas les mêmes places. C'est ce qui permet à deux usagers de partager le
     * train sur C→B, l'un allant de C à B, l'autre de C à A.</p>
     *
     * @param reservation données de la réservation
     * @return la réservation créée
     */
    @Transactional
    public Reservation reserver(Reservation reservation) {
        if (reservation == null || reservation.getUsager() == null || reservation.getUsager().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'usager est obligatoire");
        }
        if (reservation.getTrajetId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le trajet est obligatoire");
        }
        int fenetre = reservation.getPlacesFenetre() == null ? 0 : reservation.getPlacesFenetre();
        int couloir = reservation.getPlacesCouloir() == null ? 0 : reservation.getPlacesCouloir();
        if (fenetre < 0 || couloir < 0 || fenetre + couloir == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Au moins une place est nécessaire");
        }

        TrajetDAO trajet = trajetRepository.findById(reservation.getTrajetId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Trajet introuvable"));
        int departIndex = indexOf(trajet, reservation.getGareDepart());
        int arriveeIndex = indexOf(trajet, reservation.getGareArrivee());
        if (departIndex < 0 || arriveeIndex < 0 || departIndex >= arriveeIndex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Section de trajet invalide");
        }

        TrainDAO train = trainRepository.findByMatricule(trajet.getTrainMatricule())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Train du trajet introuvable"));
        Capacite capacite = capacite(train);
        if (capacite.fenetre() == 0 && capacite.couloir() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce train n'a aucune place");
        }

        int utiliseFenetre = 0;
        int utiliseCouloir = 0;
        for (ReservationDAO existante : repository.findByTrajetId(trajet.getId())) {
            int existanteDepart = indexOf(trajet, existante.getGareDepart());
            int existanteArrivee = indexOf(trajet, existante.getGareArrivee());
            boolean chevauchement = existanteDepart >= 0 && existanteArrivee > existanteDepart
                    && existanteDepart < arriveeIndex && departIndex < existanteArrivee;
            if (chevauchement) {
                utiliseFenetre += existante.getPlacesFenetre();
                utiliseCouloir += existante.getPlacesCouloir();
            }
        }
        if (utiliseFenetre + fenetre > capacite.fenetre()
                || utiliseCouloir + couloir > capacite.couloir()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Plus assez de places sur cette section");
        }

        ReservationDAO saved = repository.save(DtoMapper.versDao(reservation));
        return DtoMapper.versDto(saved);
    }

    /**
     * Liste les réservations.
     *
     * @return les réservations
     */
    @Transactional(readOnly = true)
    public List<Reservation> lister() {
        return StreamSupport.stream(repository.findAll().spliterator(), false)
                .map(DtoMapper::versDto)
                .toList();
    }

    /**
     * Recherche une réservation par son identifiant.
     *
     * @param id identifiant de la réservation
     * @return la réservation
     * @throws ResponseStatusException si la réservation est introuvable
     */
    @Transactional(readOnly = true)
    public Reservation trouver(Long id) {
        return repository.findById(id)
                .map(DtoMapper::versDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
    }

    /**
     * Annule une réservation, ce qui libère les places qu'elle occupait.
     *
     * @param id identifiant de la réservation
     * @throws ResponseStatusException si la réservation est introuvable
     */
    @Transactional
    public void annuler(Long id) {
        ReservationDAO dao = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
        repository.delete(dao);
    }

    private Capacite capacite(TrainDAO train) {
        int fenetre = train.getWagons().stream().mapToInt(wagon -> wagon.getPlacesFenetre()).sum();
        int couloir = train.getWagons().stream().mapToInt(wagon -> wagon.getPlacesCouloir()).sum();
        return new Capacite(fenetre, couloir);
    }

    private int indexOf(TrajetDAO trajet, String gare) {
        if (gare == null) {
            return -1;
        }
        List<ArretDAO> arrets = trajet.getArrets();
        for (int index = 0; index < arrets.size(); index++) {
            if (arrets.get(index).getGare().equalsIgnoreCase(gare)) {
                return index;
            }
        }
        return -1;
    }

    private record Capacite(int fenetre, int couloir) {
    }
}
