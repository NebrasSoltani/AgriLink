package tn.agrilink.backend.qualitycertificationservice.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.agrilink.backend.qualitycertificationservice.enums.DecisionQualite;
import tn.agrilink.backend.qualitycertificationservice.enums.StatutControle;
import tn.agrilink.backend.qualitycertificationservice.enums.TypeControle;


import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Donnees d'un controle qualite realise sur une recolte")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ControleQualiteDTO {

    @Schema(description = "Identifiant unique du controle", example = "10")
    private Long idControle;
    @Schema(description = "Date et heure du controle")
    private LocalDateTime dateControle;
    @Schema(description = "Type/etape du controle qualite", example = "RECEPTION")
    private TypeControle typeControle;
    @Schema(description = "Decision qualite", example = "CONFORME")
    private DecisionQualite decision;
    @Schema(description = "Observations du responsable qualite", example = "Lot conforme aux normes visuelles et sanitaires.")
    private String observations;
    @Schema(description = "Statut du controle", example = "EN_COURS")
    private StatutControle statut;
    @Schema(description = "Identifiant UUID de la recolte controlee (MS2)")
    private UUID recolteId;
    @Schema(description = "Identifiant interne du responsable qualite", example = "3")
    private Long idResponsable;
    @Schema(description = "Prenom du responsable qualite", example = "Sami")
    private String responsableFirstName;
    @Schema(description = "Nom du responsable qualite", example = "Trabelsi")
    private String responsableLastName;
}
