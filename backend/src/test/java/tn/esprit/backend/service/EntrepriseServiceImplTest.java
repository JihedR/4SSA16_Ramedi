package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    private final Entreprise esprit = Entreprise.builder().id(1L).nom("ESPRIT").adresse("Ariana").build();

    @Test
    void addAndUpdateSaveTheEntreprise() {
        when(entrepriseRepository.save(esprit)).thenReturn(esprit);

        assertEquals("ESPRIT", service.addEntreprise(esprit).getNom());
        assertEquals("Ariana", service.updateEntreprise(esprit).getAdresse());
        verify(entrepriseRepository, times(2)).save(esprit);
    }

    @Test
    void deleteCallsTheRepository() {
        service.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getByIdReturnsTheEntrepriseOrNull() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(esprit));
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertSame(esprit, service.getEntrepriseById(1L));
        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void getAllReturnsTheList() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(esprit));
        assertEquals(1, service.getAllEntreprises().size());
    }
}
