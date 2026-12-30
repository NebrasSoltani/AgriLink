package tn.agrilink.backend.qualitycertificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tn.agrilink.backend.qualitycertificationservice.enums.StatutControle;

@Schema(description = "Requete de changement de statut d'un controle qualite")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChangerStatutControleDTO {

    @Schema(description = "Nouveau statut du controle", example = "TERMINE", requiredMode = Schema.RequiredMode.REQUIRED)
    private StatutControle statut;
}
