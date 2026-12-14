package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Gare;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GareServiceTest {

    @Mock
    private GareRepository repository;

    @InjectMocks
    private GareService service;

    @Test
    void creer_gare_ok() {
        when(repository.findByNomIgnoreCase("Le Mans")).thenReturn(Optional.empty());
        when(repository.save(any(GareDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Gare gare = service.creer(new Gare("Le Mans", 2));

        assertEquals("Le Mans", gare.getNom());
        assertEquals(2, gare.getNombreQuais());
    }

    @Test
    void creer_gare_sans_nom_leve_400() {
        assertThrows(org.springframework.web.server.ResponseStatusException.class,
                () -> service.creer(new Gare(" ", 1)));
    }
}
