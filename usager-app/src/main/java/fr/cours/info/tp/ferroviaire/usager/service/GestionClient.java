package fr.cours.info.tp.ferroviaire.usager.service;

import fr.cours.info.tp.ferroviaire.usager.dto.GareView;
import fr.cours.info.tp.ferroviaire.usager.dto.ReservationRequest;
import fr.cours.info.tp.ferroviaire.usager.dto.ReservationView;
import fr.cours.info.tp.ferroviaire.usager.dto.TrajetView;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Client REST de l'application de gestion.
 */
@Service
public class GestionClient {

    private final RestClient restClient;

    /**
     * Construit le client.
     *
     * @param baseUrl URL de base de l'application de gestion
     */
    public GestionClient(@Value("${gestion.api.url:http://localhost:8080}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    /**
     * Liste les gares.
     *
     * @return les gares
     */
    public List<GareView> listerGares() {
        List<GareView> gares = restClient.get()
                .uri("/gares")
                .retrieve()
                .body(new ParameterizedTypeReference<List<GareView>>() {
                });
        return gares == null ? List.of() : gares;
    }

    /**
     * Recherche des trajets entre deux gares.
     *
     * @param depart  gare de départ
     * @param arrivee gare d'arrivée
     * @return les trajets
     */
    public List<TrajetView> rechercherTrajets(String depart, String arrivee) {
        List<TrajetView> trajets = restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/trajets/rechercher")
                        .queryParam("depart", depart)
                        .queryParam("arrivee", arrivee)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<TrajetView>>() {
                });
        return trajets == null ? List.of() : trajets;
    }

    /**
     * Réserve des places sur une section de trajet.
     *
     * @param request demande de réservation
     * @return la réservation créée
     */
    public ReservationView reserver(ReservationRequest request) {
        return restClient.post()
                .uri("/reservations")
                .body(request)
                .retrieve()
                .body(ReservationView.class);
    }
}
