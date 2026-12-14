package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.ReservationService;
import org.openapitools.api.ReservationsApi;
import org.openapitools.model.Reservation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Contrôleur REST des réservations.
 */
@RestController
public class ReservationController {

    private final ReservationService service;

    /**
     * Construit le contrôleur.
     *
     * @param service service des réservations
     */
    @Autowired
    public ReservationController(ReservationService service) {
        this.service = service;
    }

    /**
     * Liste les réservations.
     *
     * @return les réservations
     */
    @GetMapping(ReservationsApi.PATH_LISTER_RESERVATIONS)
    public List<Reservation> listerReservations() {
        return service.lister();
    }

    /**
     * Réserve des places sur une section de trajet.
     *
     * @param reservation données de la réservation
     * @return la réservation créée
     */
    @PostMapping(ReservationsApi.PATH_RESERVER)
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation reserver(@Valid @RequestBody Reservation reservation) {
        return service.reserver(reservation);
    }
}
