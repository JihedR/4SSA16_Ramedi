package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl service;

    private final Projet projet = Projet.builder().id(1L).sujet("Pipeline CI/CD").build();

    @Test
    void addAndUpdateSaveTheProjet() {
        when(projetRepository.save(projet)).thenReturn(projet);

        assertEquals("Pipeline CI/CD", service.addProjet(projet).getSujet());
        assertSame(projet, service.updateProjet(projet));
        verify(projetRepository, times(2)).save(projet);
    }

    @Test
    void deleteCallsTheRepository() {
        service.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getByIdReturnsTheProjetOrNull() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(projet, service.getProjetById(1L));
        assertNull(service.getProjetById(99L));
    }

    @Test
    void getAllReturnsTheList() {
        when(projetRepository.findAll()).thenReturn(List.of(projet));
        assertEquals(1, service.getAllProjets().size());
    }
}
