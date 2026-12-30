package tn.agrilink.backend.qualitycertificationservice.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.agrilink.backend.qualitycertificationservice.dto.ApiErrorResponse;
import tn.agrilink.backend.qualitycertificationservice.dto.SuiviRecolteQualiteDTO;
import tn.agrilink.backend.qualitycertificationservice.services.SuiviRecolteQualiteService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/qualite-agricole/suivis-recoltes")
@AllArgsConstructor
@Tag(name = "Suivis Recoltes Qualite", description = "Suivi du cycle de controle qualite des recoltes declarees via RabbitMQ")
@SecurityRequirement(name = "bearerAuth")
public class SuiviRecolteQualiteController {

    private final SuiviRecolteQualiteService suiviRecolteQualiteService;

    @Operation(summary = "Lister tous les suivis qualite des recoltes")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des suivis recuperee"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public List<SuiviRecolteQualiteDTO> listerTousLesSuivis() {
        return suiviRecolteQualiteService.listerTousLesSuivis();
    }

    @Operation(summary = "Consulter le suivi qualite d'une recolte par recolteId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Suivi qualite trouve",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = SuiviRecolteQualiteDTO.class))),
            @ApiResponse(responseCode = "400", description = "UUID de recolte invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Suivi introuvable pour cette recolte",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/recolte/{recolteId}")
    public SuiviRecolteQualiteDTO consulterParRecolte(
            @Parameter(description = "Identifiant UUID de la recolte", required = true)
            @PathVariable UUID recolteId) {
        return suiviRecolteQualiteService.consulterParRecolteId(recolteId);
    }
}
