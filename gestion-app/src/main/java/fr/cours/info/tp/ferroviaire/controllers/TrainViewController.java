package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/**
 * Contrôleur des vues HTML Thymeleaf.
 */
@Controller
public class TrainViewController {

    private final TrainService service;

    /**
     * Construit le contrôleur.
     *
     * @param service service des trains
     */
    @Autowired
    public TrainViewController(TrainService service) {
        this.service = service;
    }

    /**
     * Affiche la vue HTML d'un train.
     *
     * @param matricule matricule du train
     * @param model     modèle Thymeleaf
     * @return le nom du template
     */
    @GetMapping("/ihm/train")
    public String ihmConsulterTrain(
            @RequestParam(value = "matricule", required = true) String matricule,
            Model model) {
        try {
            model.addAttribute("train", service.rechercher(matricule));
        } catch (ResponseStatusException exception) {
            model.addAttribute("erreur", "Train introuvable pour le matricule " + matricule);
        }
        return "ihm_train";
    }
}
