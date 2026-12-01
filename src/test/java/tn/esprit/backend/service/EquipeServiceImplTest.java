package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;
    @Mock
    EntrepriseRepository entrepriseRepository;
    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    private Equipe equipe(Long id, String nom) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom(nom);
        e.setSpecialite("Backend");
        return e;
    }

    @Test
    void addEquipe_sauvegarde() {
        Equipe e = equipe(null, "Alpha");
        when(equipeRepository.save(e)).thenReturn(equipe(1L, "Alpha"));
        assertThat(equipeService.addEquipe(e).getId()).isEqualTo(1L);
    }

    @Test
    void updateEquipe_appelleSave() {
        Equipe e = equipe(1L, "Beta");
        when(equipeRepository.save(e)).thenReturn(e);
        assertThat(equipeService.updateEquipe(e).getNom()).isEqualTo("Beta");
    }

    @Test
    void deleteEquipe_appelleDeleteById() {
        equipeService.deleteEquipe(4L);
        verify(equipeRepository).deleteById(4L);
    }

    @Test
    void getEquipeById_existanteEtInexistante() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe(1L, "Alpha")));
        when(equipeRepository.findById(2L)).thenReturn(Optional.empty());
        assertThat(equipeService.getEquipeById(1L).getNom()).isEqualTo("Alpha");
        assertThat(equipeService.getEquipeById(2L)).isNull();
    }

    @Test
    void getAllEquipes_etParEntreprise() {
        when(equipeRepository.findAll()).thenReturn(List.of(equipe(1L, "A"), equipe(2L, "B")));
        when(equipeRepository.findByEntrepriseId(10L)).thenReturn(List.of(equipe(1L, "A")));
        assertThat(equipeService.getAllEquipes()).hasSize(2);
        assertThat(equipeService.getEquipesByEntreprise(10L)).hasSize(1);
    }

    @Test
    void assignEquipeToEntreprise_associeLEntreprise() {
        Equipe e = equipe(1L, "Alpha");
        Entreprise ent = new Entreprise();
        ent.setId(10L);
        ent.setNom("Esprit");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(10L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 10L);

        assertThat(result.getEntreprise().getNom()).isEqualTo("Esprit");
        verify(equipeRepository).save(e);
    }

    @Test
    void assignEquipeToProjet_ajouteLeProjet() {
        Equipe e = equipe(1L, "Alpha");
        Projet p = new Projet();
        p.setId(20L);
        p.setSujet("DevOps");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(projetRepository.findById(20L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToProjet(1L, 20L);

        assertThat(result.getProjets()).containsExactly(p);
    }
}
