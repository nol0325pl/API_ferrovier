package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrainService;
import org.openapitools.api.TrainApi;
import org.openapitools.api.TrainsApi;
import org.openapitools.model.Train;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Contrôleur REST des trains.
 */
@RestController
public class TrainController {

    private final TrainService service;

    /**
     * Construit le contrôleur.
     *
     * @param service service des trains
     */
    @Autowired
    public TrainController(TrainService service) {
        this.service = service;
    }

    /**
     * Consulte un train par son matricule.
     *
     * @param matricule matricule du train
     * @return le train
     */
    @GetMapping(TrainApi.PATH_CONSULTER_TRAIN)
    public Train consulterTrain(@RequestParam(value = "matricule", required = true) String matricule) {
        return service.rechercher(matricule);
    }

    /**
     * Liste les trains.
     *
     * @return les trains
     */
    @GetMapping(TrainsApi.PATH_LISTER_TRAINS)
    public List<Train> listerTrains() {
        return service.lister();
    }

    /**
     * Crée un train avec ses wagons.
     *
     * @param train données du train
     * @return le train créé
     */
    @PostMapping(TrainsApi.PATH_CREER_TRAIN)
    @ResponseStatus(HttpStatus.CREATED)
    public Train creerTrain(@Valid @RequestBody Train train) {
        return service.enregistrer(train);
    }
}
