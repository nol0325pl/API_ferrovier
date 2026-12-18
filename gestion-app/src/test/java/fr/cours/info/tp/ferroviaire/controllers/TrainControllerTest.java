package fr.cours.info.tp.ferroviaire.controllers;

import fr.cours.info.tp.ferroviaire.services.TrainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Train;
import org.openapitools.model.Wagon;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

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
class TrainControllerTest {

    @Mock
    private TrainService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TrainController(service)).build();
    }

    @Test
    void consulter_train_renvoie_200_et_le_json() throws Exception {
        Train train = new Train("1234", "TER", 160);
        train.addWagonsItem(new Wagon(1, 10, 10));
        when(service.rechercher("1234")).thenReturn(train);

        mockMvc.perform(get("/train/consulter").param("matricule", "1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricule").value("1234"))
                .andExpect(jsonPath("$.wagons[0].numero").value(1));
    }

    @Test
    void consulter_train_inconnu_renvoie_404() throws Exception {
        when(service.rechercher("0000"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Train introuvable"));

        mockMvc.perform(get("/train/consulter").param("matricule", "0000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void creer_train_renvoie_201() throws Exception {
        Train cree = new Train("TER-002", "TER", 160);
        when(service.enregistrer(any(Train.class))).thenReturn(cree);

        mockMvc.perform(post("/trains")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matricule\":\"TER-002\",\"type\":\"TER\",\"vitesseMax\":160,\"wagons\":[]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matricule").value("TER-002"));
    }

    @Test
    void modifier_train_renvoie_200() throws Exception {
        Train modifie = new Train("1234", "TGV", 320);
        when(service.modifier(eq("1234"), any(Train.class))).thenReturn(modifie);

        mockMvc.perform(put("/trains/1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"matricule\":\"1234\",\"type\":\"TGV\",\"vitesseMax\":320,\"wagons\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("TGV"))
                .andExpect(jsonPath("$.vitesseMax").value(320));
    }

    @Test
    void supprimer_train_renvoie_204() throws Exception {
        mockMvc.perform(delete("/trains/1234"))
                .andExpect(status().isNoContent());

        verify(service).supprimer("1234");
    }

    @Test
    void ajouter_wagon_renvoie_201() throws Exception {
        Train train = new Train("1234", "TER", 160);
        train.addWagonsItem(new Wagon(3, 15, 15));
        when(service.ajouterWagon(eq("1234"), any(Wagon.class))).thenReturn(train);

        mockMvc.perform(post("/trains/1234/wagons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numero\":3,\"placesFenetre\":15,\"placesCouloir\":15}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.wagons[0].numero").value(3));
    }

    @Test
    void retirer_wagon_renvoie_200() throws Exception {
        Train train = new Train("1234", "TER", 160);
        when(service.retirerWagon("1234", 2)).thenReturn(train);

        mockMvc.perform(delete("/trains/1234/wagons/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matricule").value("1234"));
    }
}
