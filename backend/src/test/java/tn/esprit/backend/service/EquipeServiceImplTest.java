package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;
    @Mock
    EntrepriseRepository entrepriseRepository;
    @Mock
    ProjetRepository projetRepository;

    EquipeServiceImpl service;
    Equipe equipe;

    @BeforeEach
    void setUp() {
        service = new EquipeServiceImpl(equipeRepository, entrepriseRepository, projetRepository);
        equipe = Equipe.builder().id(1L).nom("DevOps").specialite("CI/CD").projets(new ArrayList<>()).build();
    }

    @Test
    void addAndUpdateSaveTheEquipe() {
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertEquals("DevOps", service.addEquipe(equipe).getNom());
        assertEquals("CI/CD", service.updateEquipe(equipe).getSpecialite());
        verify(equipeRepository, times(2)).save(equipe);
    }

    @Test
    void deleteCallsTheRepository() {
        service.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getByIdReturnsTheEquipeOrNull() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(equipe, service.getEquipeById(1L));
        assertNull(service.getEquipeById(99L));
    }

    @Test
    void listsAreReturned() {
        when(equipeRepository.findAll()).thenReturn(List.of(equipe));
        when(equipeRepository.findByEntrepriseId(5L)).thenReturn(List.of(equipe));

        assertEquals(1, service.getAllEquipes().size());
        assertEquals(1, service.getEquipesByEntreprise(5L).size());
    }

    @Test
    void assignToEntrepriseSetsTheEntreprise() {
        Entreprise entreprise = Entreprise.builder().id(5L).nom("ESPRIT").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(5L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertSame(entreprise, service.assignEquipeToEntreprise(1L, 5L).getEntreprise());
    }

    @Test
    void assignToProjetAddsTheProjet() {
        Projet projet = Projet.builder().id(7L).sujet("Kubernetes").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        assertTrue(service.assignEquipeToProjet(1L, 7L).getProjets().contains(projet));
    }

    @Test
    void assignFailsWhenTheEquipeDoesNotExist() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.assignEquipeToEntreprise(99L, 5L));
        assertThrows(RuntimeException.class, () -> service.assignEquipeToProjet(99L, 7L));
    }
}
