package fr.cours.info.tp.ferroviaire.services;

import fr.cours.info.tp.ferroviaire.bdd.models.GareDAO;
import fr.cours.info.tp.ferroviaire.bdd.repositories.GareRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Gare;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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

    @Test
    void creer_gare_nom_deja_pris_leve_409() {
        when(repository.findByNomIgnoreCase("Le Mans")).thenReturn(Optional.of(new GareDAO("Le Mans", 1)));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.creer(new Gare("Le Mans", 2)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void consulter_gare_ok() {
        GareDAO dao = new GareDAO("Le Mans", 2);
        dao.setId(3L);
        when(repository.findById(3L)).thenReturn(Optional.of(dao));

        Gare gare = service.trouver(3L);

        assertEquals(3L, gare.getId());
        assertEquals("Le Mans", gare.getNom());
    }

    @Test
    void consulter_gare_inconnue_leve_404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.trouver(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void modifier_gare_ok() {
        GareDAO dao = new GareDAO("Le Mans", 1);
        dao.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(dao));
        when(repository.findByNomIgnoreCase("Le Mans Gare")).thenReturn(Optional.empty());
        when(repository.save(any(GareDAO.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Gare gare = service.modifier(1L, new Gare("Le Mans Gare", 3));

        assertEquals("Le Mans Gare", gare.getNom());
        assertEquals(3, gare.getNombreQuais());
    }

    @Test
    void modifier_gare_nom_appartenant_a_une_autre_gare_leve_409() {
        GareDAO dao = new GareDAO("Le Mans", 1);
        dao.setId(1L);
        GareDAO autre = new GareDAO("Paris", 2);
        autre.setId(2L);
        when(repository.findById(1L)).thenReturn(Optional.of(dao));
        when(repository.findByNomIgnoreCase("Paris")).thenReturn(Optional.of(autre));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.modifier(1L, new Gare("Paris", 2)));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void modifier_gare_inconnue_leve_404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.modifier(99L, new Gare("Paris", 2)));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void supprimer_gare_ok() {
        GareDAO dao = new GareDAO("Le Mans", 1);
        dao.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(dao));

        service.supprimer(1L);

        verify(repository).delete(dao);
    }

    @Test
    void supprimer_gare_inconnue_leve_404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.supprimer(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
