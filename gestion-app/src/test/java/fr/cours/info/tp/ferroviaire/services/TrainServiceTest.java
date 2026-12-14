package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.TrainDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.TrainRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Train;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainServiceTest {

    @Mock
    private TrainRepository repository;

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
}
