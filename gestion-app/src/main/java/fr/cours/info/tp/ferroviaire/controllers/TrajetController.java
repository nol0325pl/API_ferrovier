package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrajetService;
import org.openapitools.api.TrajetsApi;
import org.openapitools.model.Trajet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Contrôleur REST des trajets.
 */
@RestController
public class TrajetController {

    private final TrajetService service;

    /**
     * Construit le contrôleur.
     *
     * @param service service des trajets
     */
    @Autowired
    public TrajetController(TrajetService service) {
        this.service = service;
    }

    /**
     * Liste les trajets.
     *
     * @return les trajets
     */
    @GetMapping(TrajetsApi.PATH_LISTER_TRAJETS)
    public List<Trajet> listerTrajets() {
        return service.lister();
    }

    /**
     * Crée un trajet.
     *
     * @param trajet données du trajet
     * @return le trajet créé
     */
    @PostMapping(TrajetsApi.PATH_CREER_TRAJET)
    @ResponseStatus(HttpStatus.CREATED)
    public Trajet creerTrajet(@Valid @RequestBody Trajet trajet) {
        return service.creer(trajet);
    }

    /**
     * Recherche des trajets entre deux gares.
     *
     * @param depart  gare de départ
     * @param arrivee gare d'arrivée
     * @return les trajets correspondants
     */
    @GetMapping(TrajetsApi.PATH_RECHERCHER_TRAJETS)
    public List<Trajet> rechercherTrajets(
            @RequestParam("depart") String depart,
            @RequestParam("arrivee") String arrivee) {
        return service.rechercher(depart, arrivee);
    }

    /**
     * Consulte un trajet par son identifiant.
     *
     * @param id identifiant du trajet
     * @return le trajet
     */
    @GetMapping(TrajetsApi.PATH_CONSULTER_TRAJET)
    public Trajet consulterTrajet(@PathVariable("id") Long id) {
        return service.trouver(id);
    }

    /**
     * Supprime un trajet.
     *
     * @param id identifiant du trajet
     */
    @DeleteMapping(TrajetsApi.PATH_SUPPRIMER_TRAJET)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerTrajet(@PathVariable("id") Long id) {
        service.supprimer(id);
    }
}
