package tn.agrilink.qualitycertificationservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.agrilink.backend.qualitycertificationservice.entity.ControleQualite;
import tn.agrilink.backend.qualitycertificationservice.entity.SuiviRecolteQualite;
import tn.agrilink.backend.qualitycertificationservice.enums.DecisionQualite;
import tn.agrilink.backend.qualitycertificationservice.enums.StatutControle;
import tn.agrilink.backend.qualitycertificationservice.enums.TypeControle;
import tn.agrilink.backend.qualitycertificationservice.repository.ControleQualiteRepository;
import tn.agrilink.backend.qualitycertificationservice.repository.ProcessedEventRepository;
import tn.agrilink.backend.qualitycertificationservice.repository.SuiviRecolteQualiteRepository;
import tn.agrilink.backend.qualitycertificationservice.services.SuiviRecolteQualiteService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuiviRecolteQualiteServiceTest {

    @Mock
    private SuiviRecolteQualiteRepository suiviRepository;
    @Mock
    private ProcessedEventRepository processedEventRepository;
    @Mock
    private ControleQualiteRepository controleRepository;

    @InjectMocks
    private SuiviRecolteQualiteService service;

    private UUID recolteId;
    private SuiviRecolteQualite suivi;

    @BeforeEach
    void setUp() {
        recolteId = UUID.randomUUID();
        suivi = new SuiviRecolteQualite();
        suivi.setRecolteId(recolteId);
        when(suiviRepository.findByRecolteId(recolteId)).thenReturn(Optional.of(suivi));
    }

    @Test
    void activeControlTakesPrecedenceOverCompletedControls() {
        ControleQualite receptionEnCours = new ControleQualite();
        receptionEnCours.setTypeControle(TypeControle.RECEPTION);
        receptionEnCours.setStatut(StatutControle.EN_COURS);

        when(controleRepository.findByRecolteId(recolteId)).thenReturn(List.of(receptionEnCours));

        service.recalculerStatut(recolteId);

        assertThat(suivi.getStatutSuivi()).isEqualTo(SuiviRecolteQualite.StatutSuiviQualite.RECEPTION_EN_COURS);
    }

    @Test
    void completedControlSetsCompletedStatusWhenNoActiveControlExists() {
        ControleQualite receptionValidee = new ControleQualite();
        receptionValidee.setTypeControle(TypeControle.RECEPTION);
        receptionValidee.setStatut(StatutControle.TERMINE);
        receptionValidee.setDecision(DecisionQualite.CONFORME);

        when(controleRepository.findByRecolteId(recolteId)).thenReturn(List.of(receptionValidee));

        service.recalculerStatut(recolteId);

        assertThat(suivi.getStatutSuivi()).isEqualTo(SuiviRecolteQualite.StatutSuiviQualite.EN_ATTENTE_STOCKAGE);
    }

    @Test
    void onlyCancelledOrMissingControlsLeaveHarvestWaiting() {
        when(controleRepository.findByRecolteId(recolteId)).thenReturn(List.of());

        service.recalculerStatut(recolteId);

        assertThat(suivi.getStatutSuivi()).isEqualTo(SuiviRecolteQualite.StatutSuiviQualite.EN_ATTENTE_RECEPTION);
    }
}
