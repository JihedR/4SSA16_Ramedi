package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ControllersTest {

    @Mock
    IEntrepriseService entrepriseService;
    @Mock
    IEquipeService equipeService;
    @Mock
    IProjetService projetService;
    @Mock
    IProjetDetailleService projetDetailleService;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(
                new EntrepriseController(entrepriseService),
                new EquipeController(equipeService),
                new ProjetController(projetService),
                new ProjetDetailleController(projetDetailleService)).build();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/entreprise/all", "/entreprise/get/1",
            "/equipe/all", "/equipe/get/1", "/equipe/by-entreprise/1",
            "/projet/all", "/projet/get/1",
            "/projet-detaille/all", "/projet-detaille/get/1", "/projet-detaille/by-projet/1"})
    void getEndpointsAnswer(String url) throws Exception {
        mvc.perform(get(url)).andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/entreprise", "/equipe", "/projet", "/projet-detaille"})
    void addUpdateAndDeleteAnswer(String base) throws Exception {
        mvc.perform(post(base + "/add").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isOk());
        mvc.perform(put(base + "/update").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isOk());
        mvc.perform(delete(base + "/delete/1")).andExpect(status().isOk());
    }

    @Test
    void entreprisesAreReturnedAsJson() throws Exception {
        when(entrepriseService.getAllEntreprises())
                .thenReturn(List.of(Entreprise.builder().id(1L).nom("ESPRIT").adresse("Ariana").build()));

        mvc.perform(get("/entreprise/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("ESPRIT"));
    }

    @Test
    void addEntrepriseReturnsTheSavedOne() throws Exception {
        when(entrepriseService.addEntreprise(any()))
                .thenReturn(Entreprise.builder().id(3L).nom("ESPRIT").build());

        mvc.perform(post("/entreprise/add").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"ESPRIT\"}"))
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void assignEndpointsPassTheIds() throws Exception {
        when(equipeService.assignEquipeToEntreprise(1L, 5L)).thenReturn(Equipe.builder().id(1L).build());

        mvc.perform(put("/equipe/assign-entreprise/1/5")).andExpect(jsonPath("$.id").value(1));
        mvc.perform(put("/equipe/assign-projet/1/7")).andExpect(status().isOk());
        mvc.perform(put("/projet-detaille/assign-projet/2/7")).andExpect(status().isOk());

        verify(equipeService).assignEquipeToProjet(1L, 7L);
        verify(projetDetailleService).assignProjetDetailleToProjet(2L, 7L);
    }
}
