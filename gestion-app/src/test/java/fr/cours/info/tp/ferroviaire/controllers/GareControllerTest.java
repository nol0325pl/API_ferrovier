package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.GareService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Gare;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class GareControllerTest {

    @Mock
    private GareService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new GareController(service)).build();
    }

    @Test
    void lister_gares_renvoie_200_et_le_tableau() throws Exception {
        Gare gare = new Gare("Le Mans", 1);
        gare.setId(1L);
        when(service.lister()).thenReturn(List.of(gare));

        mockMvc.perform(get("/gares"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("Le Mans"))
                .andExpect(jsonPath("$[0].nombreQuais").value(1));
    }

    @Test
    void creer_gare_renvoie_201() throws Exception {
        Gare creee = new Gare("Laval", 2);
        creee.setId(6L);
        when(service.creer(any(Gare.class))).thenReturn(creee);

        mockMvc.perform(post("/gares")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Laval\",\"nombreQuais\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.nom").value("Laval"));
    }

    @Test
    void consulter_gare_renvoie_200() throws Exception {
        Gare gare = new Gare("Le Mans", 1);
        gare.setId(1L);
        when(service.trouver(1L)).thenReturn(gare);

        mockMvc.perform(get("/gares/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Le Mans"));
    }

    @Test
    void consulter_gare_inconnue_renvoie_404() throws Exception {
        when(service.trouver(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Gare introuvable"));

        mockMvc.perform(get("/gares/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void modifier_gare_renvoie_200() throws Exception {
        Gare modifiee = new Gare("Le Mans Gare", 3);
        modifiee.setId(1L);
        when(service.modifier(eq(1L), any(Gare.class))).thenReturn(modifiee);

        mockMvc.perform(put("/gares/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Le Mans Gare\",\"nombreQuais\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Le Mans Gare"))
                .andExpect(jsonPath("$.nombreQuais").value(3));
    }

    @Test
    void supprimer_gare_renvoie_204() throws Exception {
        mockMvc.perform(delete("/gares/1"))
                .andExpect(status().isNoContent());

        verify(service).supprimer(1L);
    }
}
