package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.TrajetDAO;
import fr.cours.info.tp.ferroviaire.bdd.models.WagonDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrajetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainServiceTest {

    @Mock
    private TrainRepository repository;

    @Mock
    private TrajetRepository trajetRepository;

    @InjectMocks
    private TrainService service;

    @Test
    void creer_matricule_ok() {
        when(repository.save(any(TrainDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Train train = service.creer("8921");

        assertEquals("8921", train.getMatricule());
        assertNotNull(train.getWagons());
        assertTrue(train.getWagons().isEmpty());
    }

    @Test
    void rechercher_matricule_ok() {
        when(repository.findByMatricule("1234"))
                .thenReturn(Optional.of(new TrainDAO("1234", "TER", 160)));

        Train train = service.rechercher("1234");

        assertEquals("1234", train.getMatricule());
        assertEquals("TER", train.getType());
        assertEquals(160, train.getVitesseMax());
    }

    @Test
    void rechercher_matricule_inconnu_leve_404() {
        when(repository.findByMatricule("0000")).thenReturn(Optional.empty());

        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> service.rechercher("0000"));
    }

    @Test
    void ajouter_wagon_ok() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));
        when(repository.save(any(TrainDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Train resultat = service.ajouterWagon("1234", new Wagon(1, 10, 12));

        assertEquals(1, resultat.getWagons().size());
        assertEquals(1, resultat.getWagons().get(0).getNumero());
        assertEquals(10, resultat.getWagons().get(0).getPlacesFenetre());
        assertEquals(12, resultat.getWagons().get(0).getPlacesCouloir());
    }

    @Test
    void ajouter_wagon_numero_deja_pris_leve_409() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        train.ajouterWagon(new WagonDAO(1, 10, 10));
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.ajouterWagon("1234", new Wagon(1, 5, 5)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void ajouter_wagon_invalide_leve_400() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.ajouterWagon("1234", new Wagon(0, 10, 10)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void ajouter_wagon_train_inconnu_leve_404() {
        when(repository.findByMatricule("9999")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.ajouterWagon("9999", new Wagon(1, 10, 10)));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void retirer_wagon_ok() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        train.ajouterWagon(new WagonDAO(1, 10, 10));
        train.ajouterWagon(new WagonDAO(2, 20, 20));
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));
        when(repository.save(any(TrainDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Train resultat = service.retirerWagon("1234", 1);

        assertEquals(1, resultat.getWagons().size());
        assertEquals(2, resultat.getWagons().get(0).getNumero());
    }

    @Test
    void retirer_wagon_inconnu_leve_404() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.retirerWagon("1234", 7));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void modifier_train_remplace_les_wagons() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        train.ajouterWagon(new WagonDAO(1, 10, 10));
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));
        when(repository.save(any(TrainDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Train demande = new Train("1234", "TGV", 300);
        demande.addWagonsItem(new Wagon(5, 20, 20));

        Train resultat = service.modifier("1234", demande);

        assertEquals("TGV", resultat.getType());
        assertEquals(300, resultat.getVitesseMax());
        assertEquals(1, resultat.getWagons().size());
        assertEquals(5, resultat.getWagons().get(0).getNumero());
    }

    @Test
    void modifier_train_matricule_different_leve_400() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.modifier("1234", new Train("5678", "TER", 160)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void modifier_train_wagons_numeros_dupliques_leve_400() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));
        Train demande = new Train("1234", "TER", 160);
        demande.addWagonsItem(new Wagon(1, 10, 10));
        demande.addWagonsItem(new Wagon(1, 20, 20));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.modifier("1234", demande));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void supprimer_train_ok() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));
        when(trajetRepository.findByTrainMatricule("1234")).thenReturn(List.of());

        service.supprimer("1234");

        verify(repository).delete(train);
    }

    @Test
    void supprimer_train_utilise_par_un_trajet_leve_409() {
        TrainDAO train = new TrainDAO("1234", "TER", 160);
        when(repository.findByMatricule("1234")).thenReturn(Optional.of(train));
        when(trajetRepository.findByTrainMatricule("1234"))
                .thenReturn(List.of(new TrajetDAO("1234", 50, 42.5)));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.supprimer("1234"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}
