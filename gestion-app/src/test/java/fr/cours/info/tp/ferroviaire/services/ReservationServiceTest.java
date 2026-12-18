package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.ArretDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.ReservationDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.ReservationRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Reservation;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests du service de réservation, notamment le scénario 4 : deux usagers
 * partagent la section C→B, l'un descend à B, l'autre continue jusqu'à A.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository repository;

    @Mock
    private TrajetRepository trajetRepository;

    @Mock
    private TrainRepository trainRepository;

    @InjectMocks
    private ReservationService service;

    @Test
    void scenario4_alice_c_vers_b_puis_bob_c_vers_a_partagent_la_section() {
        TrajetDAO trajet = trajetCBAPuisA();
        TrainDAO train = trainCapacite(3, 3);
        ReservationDAO aliceExistante = new ReservationDAO("Alice", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00", 1, 0);
        aliceExistante.setId(1L);
        when(trajetRepository.findById(2L)).thenReturn(Optional.of(trajet));
        when(trainRepository.findByMatricule("TER-001")).thenReturn(Optional.of(train));
        when(repository.findByTrajetId(2L)).thenReturn(List.of(), List.of(aliceExistante));
        when(repository.save(any(ReservationDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation reservationAlice = new Reservation("Alice", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00");
        reservationAlice.setPlacesFenetre(1);
        reservationAlice.setPlacesCouloir(0);
        Reservation alice = service.reserver(reservationAlice);

        Reservation reservationBob = new Reservation("Bob", 2L, "Gare C", "Gare A",
                "2026-12-14T09:00:00");
        reservationBob.setPlacesFenetre(2);
        reservationBob.setPlacesCouloir(0);
        Reservation bob = service.reserver(reservationBob);

        assertEquals("Alice", alice.getUsager());
        assertEquals("Gare B", alice.getGareArrivee());
        assertEquals("Bob", bob.getUsager());
        assertEquals("Gare A", bob.getGareArrivee());
        verify(repository, times(2)).save(any(ReservationDAO.class));
    }

    @Test
    void reservation_qui_chevauche_et_depasse_la_capacite_leve_409() {
        TrajetDAO trajet = trajetCBAPuisA();
        TrainDAO train = trainCapacite(2, 2);
        ReservationDAO aliceExistante = new ReservationDAO("Alice", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00", 1, 0);
        when(trajetRepository.findById(2L)).thenReturn(Optional.of(trajet));
        when(trainRepository.findByMatricule("TER-001")).thenReturn(Optional.of(train));
        when(repository.findByTrajetId(2L)).thenReturn(List.of(aliceExistante));

        Reservation reservationBob = new Reservation("Bob", 2L, "Gare C", "Gare A",
                "2026-12-14T09:00:00");
        reservationBob.setPlacesFenetre(2);
        reservationBob.setPlacesCouloir(0);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reserver(reservationBob));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void sections_non_chevauchees_ne_consomment_pas_les_memes_places() {
        TrajetDAO trajet = new TrajetDAO("TER-001", 60, 50.0);
        trajet.setId(3L);
        trajet.ajouterArret(new ArretDAO("Gare A", 1, "2026-12-14T10:00:00"));
        trajet.ajouterArret(new ArretDAO("Gare B", 1, "2026-12-14T10:20:00"));
        trajet.ajouterArret(new ArretDAO("Gare C", 1, "2026-12-14T10:40:00"));
        trajet.ajouterArret(new ArretDAO("Gare D", 1, "2026-12-14T11:00:00"));
        TrainDAO train = trainCapacite(2, 2);
        ReservationDAO existante = new ReservationDAO("Alice", 3L, "Gare A", "Gare B",
                "2026-12-14T10:00:00", 2, 0);
        when(trajetRepository.findById(3L)).thenReturn(Optional.of(trajet));
        when(trainRepository.findByMatricule("TER-001")).thenReturn(Optional.of(train));
        when(repository.findByTrajetId(3L)).thenReturn(List.of(existante));
        when(repository.save(any(ReservationDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reservation demande = new Reservation("Bob", 3L, "Gare C", "Gare D",
                "2026-12-14T10:40:00");
        demande.setPlacesFenetre(2);
        demande.setPlacesCouloir(0);

        Reservation creee = service.reserver(demande);

        assertEquals("Bob", creee.getUsager());
    }

    @Test
    void reservation_section_invalide_leve_400() {
        when(trajetRepository.findById(2L)).thenReturn(Optional.of(trajetCBAPuisA()));
        Reservation demande = new Reservation("Bob", 2L, "Gare A", "Gare C",
                "2026-12-14T09:00:00");
        demande.setPlacesFenetre(1);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reserver(demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void reservation_sans_aucune_place_leve_400() {
        Reservation demande = new Reservation("Bob", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00");
        demande.setPlacesFenetre(0);
        demande.setPlacesCouloir(0);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reserver(demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void reservation_usager_vide_leve_400() {
        Reservation demande = new Reservation(" ", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00");
        demande.setPlacesFenetre(1);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reserver(demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void reservation_trajet_inconnu_leve_404() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());
        Reservation demande = new Reservation("Bob", 99L, "Gare C", "Gare B",
                "2026-12-14T09:00:00");
        demande.setPlacesFenetre(1);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.reserver(demande));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void consulter_reservation_ok() {
        ReservationDAO dao = new ReservationDAO("Alice", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00", 1, 0);
        dao.setId(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(dao));

        Reservation reservation = service.trouver(5L);

        assertEquals(5L, reservation.getId());
        assertEquals("Alice", reservation.getUsager());
        assertEquals(1, reservation.getPlacesFenetre());
    }

    @Test
    void consulter_reservation_inconnue_leve_404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.trouver(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void annuler_reservation_ok() {
        ReservationDAO dao = new ReservationDAO("Alice", 2L, "Gare C", "Gare B",
                "2026-12-14T09:00:00", 1, 0);
        dao.setId(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(dao));

        service.annuler(5L);

        verify(repository).delete(dao);
    }

    @Test
    void annuler_reservation_inconnue_leve_404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.annuler(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    private static TrajetDAO trajetCBAPuisA() {
        TrajetDAO trajet = new TrajetDAO("TER-001", 50, 43.0);
        trajet.setId(2L);
        trajet.ajouterArret(new ArretDAO("Gare C", 1, "2026-12-14T09:00:00"));
        trajet.ajouterArret(new ArretDAO("Gare B", 1, "2026-12-14T09:20:00"));
        trajet.ajouterArret(new ArretDAO("Gare A", 1, "2026-12-14T09:50:00"));
        return trajet;
    }

    private static TrainDAO trainCapacite(int fenetre, int couloir) {
        TrainDAO train = new TrainDAO("TER-001", "TER", 160);
        train.ajouterWagon(new WagonDAO(1, fenetre, couloir));
        return train;
    }
}
