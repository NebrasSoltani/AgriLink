package tn.agrilink.backend.qualitycertificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.agrilink.backend.qualitycertificationservice.entity.SuiviRecolteQualite.StatutSuiviQualite;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Suivi du cycle de controle qualite d'une recolte declaree via RabbitMQ")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SuiviRecolteQualiteDTO {

    @Schema(description = "Identifiant interne du suivi", example = "1")
    private Long idSuivi;
    @Schema(description = "Identifiant UUID de la recolte")
    private UUID recolteId;
    @Schema(description = "Identifiant UUID du produit agricole")
    private UUID productId;
    @Schema(description = "Identifiant UUID de l'agriculteur")
    private UUID agriculteurId;
    @Schema(description = "Quantite totale declaree", example = "500.0")
    private Double totalQuantity;
    @Schema(description = "Date de la recolte", example = "2026-12-01")
    private LocalDate harvestDate;
    @Schema(description = "Statut global de suivi qualite", example = "EN_ATTENTE_RECEPTION")
    private StatutSuiviQualite statutSuivi;
    @Schema(description = "Identifiant de l'evenement RabbitMQ source")
    private String eventId;
    @Schema(description = "Date de reception de la declaration")
    private LocalDateTime dateDeclarationRecue;
    @Schema(description = "Observations initiales")
    private String observationsInitiales;
    @Schema(description = "Prenom de l'agriculteur (enrichi via MS1)")
    private String agriculteurFirstName;
    @Schema(description = "Nom de l'agriculteur (enrichi via MS1)")
    private String agriculteurLastName;
    @Schema(description = "Telephone de l'agriculteur (enrichi via MS1)")
    private String agriculteurPhone;
    @Schema(description = "Adresse de l'agriculteur (enrichi via MS1)")
    private String agriculteurAddress;
    @Schema(description = "Statut du compte agriculteur (enrichi via MS1)")
    private String agriculteurStatus;

    public SuiviRecolteQualiteDTO(
            Long idSuivi,
            UUID recolteId,
            UUID productId,
            UUID agriculteurId,
            Double totalQuantity,
            LocalDate harvestDate,
            StatutSuiviQualite statutSuivi,
            String eventId,
            LocalDateTime dateDeclarationRecue,
            String observationsInitiales) {
        this(idSuivi, recolteId, productId, agriculteurId, totalQuantity, harvestDate,
                statutSuivi, eventId, dateDeclarationRecue, observationsInitiales,
                null, null, null, null, null);
    }
}
