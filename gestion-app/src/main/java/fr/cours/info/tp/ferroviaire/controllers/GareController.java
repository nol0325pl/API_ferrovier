package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.GareService;
import org.openapitools.api.GaresApi;
import org.openapitools.model.Gare;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Contrôleur REST des gares.
 */
@RestController
public class GareController {

    private final GareService service;

    /**
     * Construit le contrôleur.
     *
     * @param service service des gares
     */
    @Autowired
    public GareController(GareService service) {
        this.service = service;
    }

    /**
     * Liste les gares.
     *
     * @return les gares
     */
    @GetMapping(GaresApi.PATH_LISTER_GARES)
    public List<Gare> listerGares() {
        return service.lister();
    }

    /**
     * Crée une gare.
     *
     * @param gare données de la gare
     * @return la gare créée
     */
    @PostMapping(GaresApi.PATH_CREER_GARE)
    @ResponseStatus(HttpStatus.CREATED)
    public Gare creerGare(@Valid @RequestBody Gare gare) {
        return service.creer(gare);
    }

    /**
     * Consulte une gare par son identifiant.
     *
     * @param id identifiant de la gare
     * @return la gare
     */
    @GetMapping(GaresApi.PATH_CONSULTER_GARE)
    public Gare consulterGare(@PathVariable("id") Long id) {
        return service.trouver(id);
    }

    /**
     * Modifie une gare.
     *
     * @param id   identifiant de la gare
     * @param gare nouvelles données
     * @return la gare modifiée
     */
    @PutMapping(GaresApi.PATH_MODIFIER_GARE)
    public Gare modifierGare(@PathVariable("id") Long id, @Valid @RequestBody Gare gare) {
        return service.modifier(id, gare);
    }

    /**
     * Supprime une gare.
     *
     * @param id identifiant de la gare
     */
    @DeleteMapping(GaresApi.PATH_SUPPRIMER_GARE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerGare(@PathVariable("id") Long id) {
        service.supprimer(id);
    }
}
