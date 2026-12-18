package fr.cours.info.tp.ferroviaire.usager.controllers;

import fr.cours.info.tp.ferroviaire.usager.dto.ArretView;
import fr.cours.info.tp.ferroviaire.usager.dto.GareView;
import fr.cours.info.tp.ferroviaire.usager.dto.ReservationRequest;
import fr.cours.info.tp.ferroviaire.usager.dto.ReservationView;
import fr.cours.info.tp.ferroviaire.usager.dto.TrajetView;
import fr.cours.info.tp.ferroviaire.usager.service.GestionClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsagerControllerTest {

    @Mock
    private GestionClient client;

    @InjectMocks
    private UsagerController controller;

    @Test
    void accueil_affiche_les_gares_du_gestionnaire() {
        when(client.listerGares()).thenReturn(List.of(new GareView(1L, "Le Mans", 1)));
        ExtendedModelMap model = new ExtendedModelMap();

        String vue = controller.accueil(model);

        assertEquals("usager_accueil", vue);
        assertEquals(1, ((List<?>) model.get("gares")).size());
        assertNull(model.get("erreur"));
    }

    @Test
    void accueil_signale_gestion_indisponible() {
        when(client.listerGares()).thenThrow(new RestClientException("connexion refusée"));
        ExtendedModelMap model = new ExtendedModelMap();

        String vue = controller.accueil(model);

        assertEquals("usager_accueil", vue);
        assertNotNull(model.get("erreur"));
        assertTrue(((List<?>) model.get("gares")).isEmpty());
    }

    @Test
    void trajets_affiche_les_resultats_de_la_recherche() {
        TrajetView trajet = new TrajetView(2L, "TER-001",
                List.of(new ArretView("Gare C", 1, "2026-12-14T09:00:00"),
                        new ArretView("Gare A", 1, "2026-12-14T09:50:00")),
                50, 43.0);
        when(client.rechercherTrajets("Gare C", "Gare A")).thenReturn(List.of(trajet));
        ExtendedModelMap model = new ExtendedModelMap();

        String vue = controller.trajets("Gare C", "Gare A", model);

        assertEquals("usager_trajets", vue);
        assertEquals("Gare C", model.get("depart"));
        assertEquals("Gare A", model.get("arrivee"));
        assertEquals(1, ((List<?>) model.get("trajets")).size());
        assertNull(model.get("erreur"));
    }

    @Test
    void trajets_signale_gestion_indisponible() {
        when(client.rechercherTrajets("Gare C", "Gare A"))
                .thenThrow(new RestClientException("connexion refusée"));
        ExtendedModelMap model = new ExtendedModelMap();

        String vue = controller.trajets("Gare C", "Gare A", model);

        assertEquals("usager_trajets", vue);
        assertNotNull(model.get("erreur"));
        assertTrue(((List<?>) model.get("trajets")).isEmpty());
    }

    @Test
    void reserver_confirme_la_reservation() {
        ReservationView creee = new ReservationView(4L, "Camille", 2L, "Gare C", "Gare A",
                "2026-12-14T09:00:00", 2, 0);
        when(client.reserver(any(ReservationRequest.class))).thenReturn(creee);
        RedirectAttributes flash = mock(RedirectAttributes.class);

        String redirection = controller.reserver("Camille", 2L, "Gare C", "Gare A",
                "2026-12-14T09:00:00", 2, 0, flash);

        assertEquals("redirect:/usager/confirmation", redirection);
        ArgumentCaptor<String> cle = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valeur = ArgumentCaptor.forClass(Object.class);
        verify(flash).addFlashAttribute(cle.capture(), valeur.capture());
        assertEquals("message", cle.getValue());
        String message = valeur.getValue().toString();
        assertTrue(message.contains("n°4"));
        assertTrue(message.contains("Camille"));
    }

    @Test
    void reserver_signale_un_refus_du_gestionnaire() {
        when(client.reserver(any(ReservationRequest.class)))
                .thenThrow(new RestClientException("409 Conflict"));
        RedirectAttributes flash = mock(RedirectAttributes.class);

        String redirection = controller.reserver("Camille", 2L, "Gare C", "Gare A",
                "2026-12-14T09:00:00", 200, 0, flash);

        assertEquals("redirect:/usager/confirmation", redirection);
        ArgumentCaptor<String> cle = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valeur = ArgumentCaptor.forClass(Object.class);
        verify(flash).addFlashAttribute(cle.capture(), valeur.capture());
        assertEquals("erreur", cle.getValue());
        assertTrue(valeur.getValue().toString().contains("refus"));
    }

    @Test
    void confirmation_retourne_le_template() {
        assertEquals("usager_confirmation", controller.confirmation());
    }

    @Test
    void formulaire_reservation_retourne_le_template_et_les_parametres() {
        ExtendedModelMap model = new ExtendedModelMap();

        String vue = controller.reservation(2L, "TER-001", "Gare C", "Gare A",
                "2026-12-14T09:00:00", model);

        assertEquals("usager_reservation", vue);
        assertEquals(2L, model.get("trajetId"));
        assertEquals("TER-001", model.get("trainMatricule"));
        assertEquals("Gare C", model.get("gareDepart"));
        assertEquals("Gare A", model.get("gareArrivee"));
    }
}
