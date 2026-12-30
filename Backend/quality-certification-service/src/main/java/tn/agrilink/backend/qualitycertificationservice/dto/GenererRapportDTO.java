package tn.agrilink.backend.qualitycertificationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Schema(description = "Parametres de generation d'un rapport PDF")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GenererRapportDTO {

    @Schema(description = "Identifiant interne du responsable qualite demandeur", example = "3")
    private Long idResponsable;
    @Schema(description = "Liste des identifiants (controles ou certifications) a inclure dans le rapport", example = "[1, 2]")
    private List<Long> ids;
}
