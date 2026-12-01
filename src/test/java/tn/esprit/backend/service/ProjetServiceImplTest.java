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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    private Projet projet(Long id, String sujet) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet(sujet);
        return p;
    }

    @Test
    void addProjet_sauvegardeLeProjet() {
        Projet p = projet(null, "DevOps");
        when(projetRepository.save(p)).thenReturn(projet(1L, "DevOps"));

        assertThat(projetService.addProjet(p).getId()).isEqualTo(1L);
        verify(projetRepository).save(p);
    }

    @Test
    void updateProjet_appelleSave() {
        Projet p = projet(1L, "Sujet modifie");
        when(projetRepository.save(p)).thenReturn(p);
        assertThat(projetService.updateProjet(p).getSujet()).isEqualTo("Sujet modifie");
    }

    @Test
    void deleteProjet_appelleDeleteById() {
        projetService.deleteProjet(3L);
        verify(projetRepository).deleteById(3L);
    }

    @Test
    void getProjetById_existantEtInexistant() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet(1L, "DevOps")));
        when(projetRepository.findById(2L)).thenReturn(Optional.empty());

        assertThat(projetService.getProjetById(1L).getSujet()).isEqualTo("DevOps");
        assertThat(projetService.getProjetById(2L)).isNull();
    }

    @Test
    void getAllProjets_retourneLaListe() {
        when(projetRepository.findAll()).thenReturn(List.of(projet(1L, "A"), projet(2L, "B"), projet(3L, "C")));
        assertThat(projetService.getAllProjets()).hasSize(3);
    }
}
