package tn.agrilink.backend.qualitycertificationservice.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.agrilink.backend.qualitycertificationservice.enums.StatutCertification;

@Schema(description = "Requete de changement de statut d'une certification")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangerStatutCertificationDTO {

    @Schema(description = "Nouveau statut de la certification", example = "EXPIREE", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatutCertification statut;
}
