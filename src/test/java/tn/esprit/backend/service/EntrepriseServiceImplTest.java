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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    private Entreprise entreprise(Long id, String nom) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom(nom);
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void addEntreprise_sauvegardeEtRetourneLEntreprise() {
        Entreprise e = entreprise(null, "Esprit");
        when(entrepriseRepository.save(e)).thenReturn(entreprise(1L, "Esprit"));

        Entreprise result = entrepriseService.addEntreprise(e);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNom()).isEqualTo("Esprit");
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_appelleSave() {
        Entreprise e = entreprise(1L, "Nouveau nom");
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertThat(entrepriseService.updateEntreprise(e).getNom()).isEqualTo("Nouveau nom");
        verify(entrepriseRepository).save(e);
    }

    @Test
    void deleteEntreprise_appelleDeleteById() {
        entrepriseService.deleteEntreprise(5L);
        verify(entrepriseRepository).deleteById(5L);
    }

    @Test
    void getEntrepriseById_existante() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise(1L, "Esprit")));
        assertThat(entrepriseService.getEntrepriseById(1L).getNom()).isEqualTo("Esprit");
    }

    @Test
    void getEntrepriseById_inexistante_retourneNull() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertThat(entrepriseService.getEntrepriseById(99L)).isNull();
    }

    @Test
    void getAllEntreprises_retourneLaListe() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise(1L, "A"), entreprise(2L, "B")));
        assertThat(entrepriseService.getAllEntreprises()).hasSize(2);
    }
}
