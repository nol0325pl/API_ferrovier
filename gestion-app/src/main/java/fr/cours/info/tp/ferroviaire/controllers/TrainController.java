package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrainService;
import org.openapitools.api.TrainApi;
import org.openapitools.api.TrainsApi;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Contrôleur REST des trains et de leurs wagons.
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

    /**
     * Modifie un train.
     *
     * @param matricule matricule du train
     * @param train     nouvelles données
     * @return le train modifié
     */
    @PutMapping(TrainsApi.PATH_MODIFIER_TRAIN)
    public Train modifierTrain(@PathVariable("matricule") String matricule, @Valid @RequestBody Train train) {
        return service.modifier(matricule, train);
    }

    /**
     * Supprime un train.
     *
     * @param matricule matricule du train
     */
    @DeleteMapping(TrainsApi.PATH_SUPPRIMER_TRAIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerTrain(@PathVariable("matricule") String matricule) {
        service.supprimer(matricule);
    }

    /**
     * Ajoute un wagon à un train.
     *
     * @param matricule matricule du train
     * @param wagon     wagon à ajouter
     * @return le train mis à jour
     */
    @PostMapping(TrainsApi.PATH_AJOUTER_WAGON)
    @ResponseStatus(HttpStatus.CREATED)
    public Train ajouterWagon(@PathVariable("matricule") String matricule, @Valid @RequestBody Wagon wagon) {
        return service.ajouterWagon(matricule, wagon);
    }

    /**
     * Retire un wagon d'un train.
     *
     * @param matricule matricule du train
     * @param numero    numéro du wagon
     * @return le train mis à jour
     */
    @DeleteMapping(TrainsApi.PATH_RETIRER_WAGON)
    public Train retirerWagon(@PathVariable("matricule") String matricule, @PathVariable("numero") int numero) {
        return service.retirerWagon(matricule, numero);
    }
}
