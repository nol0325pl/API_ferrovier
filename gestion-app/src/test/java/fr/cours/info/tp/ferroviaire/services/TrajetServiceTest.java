package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Arret;
import org.openapitools.model.Trajet;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrajetServiceTest {

    @Mock
    private TrajetRepository repository;

    @Mock
    private TrainRepository trainRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private TrajetService service;

    @Test
    void creer_trajet_calcule_la_duree() {
        when(trainRepository.findByMatricule("TER-001"))
                .thenReturn(Optional.of(new TrainDAO("TER-001", "TER", 160)));
        when(repository.save(any(TrajetDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Trajet demande = new Trajet("TER-001", List.of(
                new Arret("Gare A", 1, "2026-12-14T08:00:00"),
                new Arret("Gare B", 1, "2026-12-14T08:20:00"),
                new Arret("Gare C", 1, "2026-12-14T08:50:00")));

        Trajet trajet = service.creer(demande);

        assertEquals(50, trajet.getDureeMinutes());
        assertEquals(3, trajet.getArrets().size());
    }

    @Test
    void creer_trajet_date_invalide_leve_400() {
        when(trainRepository.findByMatricule("TER-001"))
                .thenReturn(Optional.of(new TrainDAO("TER-001", "TER", 160)));
        Trajet demande = new Trajet("TER-001", List.of(
                new Arret("Gare A", 1, "demain"),
                new Arret("Gare B", 1, "2026-12-14T08:20:00")));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.creer(demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void creer_trajet_train_inconnu_leve_400() {
        when(trainRepository.findByMatricule("0000")).thenReturn(Optional.empty());
        Trajet demande = new Trajet("0000", List.of(
                new Arret("Gare A", 1, "2026-12-14T08:00:00"),
                new Arret("Gare B", 1, "2026-12-14T08:20:00")));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.creer(demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void creer_trajet_un_seul_arret_leve_400() {
        Trajet demande = new Trajet("TER-001",
                List.of(new Arret("Gare A", 1, "2026-12-14T08:00:00")));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.creer(demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void rechercher_trajets_filtre_par_section() {
        TrajetDAO aller = trajetDao(1L, "Gare A", "Gare B", "Gare C");
        TrajetDAO retour = trajetDao(2L, "Gare C", "Gare B", "Gare A");
        when(repository.findAll()).thenReturn(List.of(aller, retour));

        List<Trajet> resultats = service.rechercher("Gare C", "Gare A");

        assertEquals(1, resultats.size());
        assertEquals(2L, resultats.get(0).getId());
    }

    @Test
    void rechercher_trajets_sens_inverse_non_trouve() {
        TrajetDAO retour = trajetDao(2L, "Gare C", "Gare B", "Gare A");
        when(repository.findAll()).thenReturn(List.of(retour));

        List<Trajet> resultats = service.rechercher("Gare A", "Gare C");

        assertEquals(0, resultats.size());
    }

    @Test
    void consulter_trajet_ok() {
        TrajetDAO dao = trajetDao(4L, "Gare A", "Gare B");
        when(repository.findById(4L)).thenReturn(Optional.of(dao));

        Trajet trajet = service.trouver(4L);

        assertEquals(4L, trajet.getId());
        assertEquals("Gare A", trajet.getArrets().get(0).getGare());
    }

    @Test
    void consulter_trajet_inconnu_leve_404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.trouver(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void supprimer_trajet_ok() {
        TrajetDAO dao = trajetDao(1L, "Gare A", "Gare B");
        when(repository.findById(1L)).thenReturn(Optional.of(dao));
        when(reservationRepository.existsByTrajetId(1L)).thenReturn(false);

        service.supprimer(1L);

        verify(repository).delete(dao);
    }

    @Test
    void supprimer_trajet_avec_reservations_leve_409() {
        TrajetDAO dao = trajetDao(1L, "Gare A", "Gare B");
        when(repository.findById(1L)).thenReturn(Optional.of(dao));
        when(reservationRepository.existsByTrajetId(1L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.supprimer(1L));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).delete(any());
    }

    private static TrajetDAO trajetDao(Long id, String... gares) {
        TrajetDAO dao = new TrajetDAO("TER-001", 50, 42.5);
        dao.setId(id);
        for (String gare : gares) {
            dao.ajouterArret(new ArretDAO(gare, 1, "2026-12-14T08:00:00"));
        }
        return dao;
    }
}
