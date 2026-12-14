package fr.cours.info.tp.ferroviaire.usager.controllers;

import fr.cours.info.tp.ferroviaire.usager.dto.GareView;
import fr.cours.info.tp.ferroviaire.usager.dto.ReservationRequest;
import fr.cours.info.tp.ferroviaire.usager.dto.ReservationView;
import fr.cours.info.tp.ferroviaire.usager.service.GestionClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Contrôleur des vues de l'application usager.
 */
@Controller
public class UsagerController {

    private final GestionClient client;

    /**
     * Construit le contrôleur.
     *
     * @param client client de l'application de gestion
     */
    public UsagerController(GestionClient client) {
        this.client = client;
    }

    /**
     * Page d'accueil avec le formulaire de recherche.
     *
     * @param model modèle Thymeleaf
     * @return le template d'accueil
     */
    @GetMapping("/")
    public String accueil(Model model) {
        try {
            model.addAttribute("gares", client.listerGares());
        } catch (RestClientException exception) {
            model.addAttribute("erreur", "Le gestionnaire est indisponible. Démarrez gestion-app sur le port 8080.");
            model.addAttribute("gares", List.<GareView>of());
        }
        return "usager_accueil";
    }

    /**
     * Recherche des trajets entre deux gares.
     *
     * @param depart  gare de départ
     * @param arrivee gare d'arrivée
     * @param model   modèle Thymeleaf
     * @return le template des résultats
     */
    @GetMapping("/usager/trajets")
    public String trajets(@RequestParam("depart") String depart,
                          @RequestParam("arrivee") String arrivee,
                          Model model) {
        model.addAttribute("depart", depart);
        model.addAttribute("arrivee", arrivee);
        try {
            model.addAttribute("trajets", client.rechercherTrajets(depart, arrivee));
        } catch (RestClientException exception) {
            model.addAttribute("erreur", "Impossible de contacter le gestionnaire.");
            model.addAttribute("trajets", List.of());
        }
        return "usager_trajets";
    }

    /**
     * Affiche le formulaire de réservation d'une section.
     *
     * @param trajetId       identifiant du trajet
     * @param trainMatricule matricule du train
     * @param gareDepart     gare de montée
     * @param gareArrivee    gare de descente
     * @param dateHeure      date et heure
     * @param model          modèle Thymeleaf
     * @return le template de réservation
     */
    @GetMapping("/usager/reservation")
    public String reservation(@RequestParam("trajetId") Long trajetId,
                              @RequestParam("trainMatricule") String trainMatricule,
                              @RequestParam("gareDepart") String gareDepart,
                              @RequestParam("gareArrivee") String gareArrivee,
                              @RequestParam("dateHeure") String dateHeure,
                              Model model) {
        model.addAttribute("trajetId", trajetId);
        model.addAttribute("trainMatricule", trainMatricule);
        model.addAttribute("gareDepart", gareDepart);
        model.addAttribute("gareArrivee", gareArrivee);
        model.addAttribute("dateHeure", dateHeure);
        return "usager_reservation";
    }

    /**
     * Envoie une réservation au gestionnaire.
     *
     * @param usager        nom de l'usager
     * @param trajetId      identifiant du trajet
     * @param gareDepart    gare de montée
     * @param gareArrivee   gare de descente
     * @param dateHeure     date et heure
     * @param placesFenetre places fenêtre
     * @param placesCouloir places couloir
     * @param redirect      attributs de redirection
     * @return redirection vers la confirmation
     */
    @PostMapping("/usager/reserver")
    public String reserver(@RequestParam("usager") String usager,
                           @RequestParam("trajetId") Long trajetId,
                           @RequestParam("gareDepart") String gareDepart,
                           @RequestParam("gareArrivee") String gareArrivee,
                           @RequestParam("dateHeure") String dateHeure,
                           @RequestParam(value = "placesFenetre", defaultValue = "0") int placesFenetre,
                           @RequestParam(value = "placesCouloir", defaultValue = "0") int placesCouloir,
                           RedirectAttributes redirect) {
        ReservationRequest request = new ReservationRequest(usager, trajetId, gareDepart,
                gareArrivee, dateHeure, placesFenetre, placesCouloir);
        try {
            ReservationView reservation = client.reserver(request);
            redirect.addFlashAttribute("message",
                    "Réservation n°" + reservation.id() + " confirmée pour " + usager
                            + " (" + gareDepart + " → " + gareArrivee + ").");
        } catch (RestClientException exception) {
            redirect.addFlashAttribute("erreur",
                    "Réservation refusée : le gestionnaire a renvoyé une erreur.");
        }
        return "redirect:/usager/confirmation";
    }

    /**
     * Page de confirmation.
     *
     * @return le template de confirmation
     */
    @GetMapping("/usager/confirmation")
    public String confirmation() {
        return "usager_confirmation";
    }
}
