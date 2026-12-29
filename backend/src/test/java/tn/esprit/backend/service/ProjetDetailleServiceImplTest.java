package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    ProjetDetaille detail;

    @BeforeEach
    void setUp() {
        detail = ProjetDetaille.builder().id(1L).technologie("Spring Boot").coutProvisoire(1500.0).build();
    }

    @Test
    void addAndUpdateSaveTheDetail() {
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertEquals("Spring Boot", service.addProjetDetaille(detail).getTechnologie());
        assertEquals(1500.0, service.updateProjetDetaille(detail).getCoutProvisoire());
        verify(projetDetailleRepository, times(2)).save(detail);
    }

    @Test
    void deleteCallsTheRepository() {
        service.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getByIdReturnsTheDetailOrNull() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(detail, service.getProjetDetailleById(1L));
        assertNull(service.getProjetDetailleById(99L));
    }

    @Test
    void listsAreReturned() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail));
        when(projetDetailleRepository.findByProjetId(7L)).thenReturn(List.of(detail));

        assertEquals(1, service.getAllProjetsDetailles().size());
        assertEquals(1, service.getProjetDetaillesByProjet(7L).size());
    }

    @Test
    void assignSetsTheProjet() {
        Projet projet = Projet.builder().id(7L).build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        assertSame(projet, service.assignProjetDetailleToProjet(1L, 7L).getProjet());
    }

    @Test
    void assignFailsWhenTheDetailDoesNotExist() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.assignProjetDetailleToProjet(99L, 7L));
    }
}
