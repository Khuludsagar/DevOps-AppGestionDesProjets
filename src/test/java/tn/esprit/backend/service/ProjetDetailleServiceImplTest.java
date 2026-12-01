package tn.esprit.backend.service;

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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille detail(Long id) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setDescription("Application de gestion");
        d.setTechnologie("Spring Boot");
        d.setCoutProvisoire(1500.0);
        d.setDateDebut(LocalDate.of(2026, 12, 1));
        return d;
    }

    @Test
    void addProjetDetaille_sauvegarde() {
        ProjetDetaille d = detail(null);
        when(projetDetailleRepository.save(d)).thenReturn(detail(1L));
        assertThat(projetDetailleService.addProjetDetaille(d).getId()).isEqualTo(1L);
    }

    @Test
    void updateProjetDetaille_appelleSave() {
        ProjetDetaille d = detail(1L);
        d.setTechnologie("Angular");
        when(projetDetailleRepository.save(d)).thenReturn(d);
        assertThat(projetDetailleService.updateProjetDetaille(d).getTechnologie()).isEqualTo("Angular");
    }

    @Test
    void deleteProjetDetaille_appelleDeleteById() {
        projetDetailleService.deleteProjetDetaille(7L);
        verify(projetDetailleRepository).deleteById(7L);
    }

    @Test
    void getProjetDetailleById_existantEtInexistant() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail(1L)));
        when(projetDetailleRepository.findById(2L)).thenReturn(Optional.empty());
        assertThat(projetDetailleService.getProjetDetailleById(1L).getCoutProvisoire()).isEqualTo(1500.0);
        assertThat(projetDetailleService.getProjetDetailleById(2L)).isNull();
    }

    @Test
    void getAllEtParProjet() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail(1L), detail(2L)));
        when(projetDetailleRepository.findByProjetId(5L)).thenReturn(List.of(detail(1L)));
        assertThat(projetDetailleService.getAllProjetsDetailles()).hasSize(2);
        assertThat(projetDetailleService.getProjetDetaillesByProjet(5L)).hasSize(1);
    }

    @Test
    void assignProjetDetailleToProjet_associeLeProjet() {
        ProjetDetaille d = detail(1L);
        Projet p = new Projet();
        p.setId(5L);
        p.setSujet("DevOps");
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(d));
        when(projetRepository.findById(5L)).thenReturn(Optional.of(p));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(projetDetailleService.assignProjetDetailleToProjet(1L, 5L).getProjet().getSujet()).isEqualTo("DevOps");
    }
}
