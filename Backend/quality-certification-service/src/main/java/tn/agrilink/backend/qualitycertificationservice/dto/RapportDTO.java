package tn.agrilink.backend.qualitycertificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.agrilink.backend.qualitycertificationservice.enums.TypeRapport;

import java.time.LocalDateTime;

@Schema(description = "Metadonnees d'un rapport PDF genere")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RapportDTO {

    @Schema(description = "Identifiant unique du rapport", example = "5")
    private Long idRapport;
    @Schema(description = "Type de rapport", example = "CONTROLE_QUALITE")
    private TypeRapport typeRapport;
    @Schema(description = "Date et heure de generation du PDF")
    private LocalDateTime dateGeneration;
    @Schema(description = "Chemin/URL d'acces au fichier PDF genere")
    private String urlRapport;
    @Schema(description = "Identifiant interne du responsable qualite", example = "3")
    private Long idResponsable;
}
