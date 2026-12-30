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
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.agrilink.backend.qualitycertificationservice.dto.ApiErrorResponse;
import tn.agrilink.backend.qualitycertificationservice.dto.RapportDTO;
import tn.agrilink.backend.qualitycertificationservice.dto.GenererRapportDTO;
import tn.agrilink.backend.qualitycertificationservice.services.IRapportService;

import java.util.List;

@RestController
@RequestMapping("/api/qualite-agricole/rapports")
@AllArgsConstructor
@Tag(name = "Rapports PDF", description = "Generation, consultation et telechargement des rapports PDF qualite et certifications")
@SecurityRequirement(name = "bearerAuth")
public class RapportController {

    private final IRapportService service;

    // Générer un rapport PDF de contrôles qualité
    @Operation(summary = "Generer un rapport PDF des controles qualite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rapport PDF genere avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RapportDTO.class))),
            @ApiResponse(responseCode = "400", description = "Parametres de generation invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Controles demandes introuvables",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/controles-qualite")
    public RapportDTO genererRapportControles(
            @RequestBody GenererRapportDTO dto) {
        return service.genererRapportControles(dto);
    }

    // Générer un rapport PDF de certifications
    @Operation(summary = "Generer un rapport PDF des certifications")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rapport PDF genere avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RapportDTO.class))),
            @ApiResponse(responseCode = "400", description = "Parametres de generation invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Certifications demandees introuvables",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/certifications")
    public RapportDTO genererRapportCertifications(
            @RequestBody GenererRapportDTO dto) {
        return service.genererRapportCertifications(dto);
    }

    // Consulter un rapport par ID
    @Operation(summary = "Consulter un rapport par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rapport trouve",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RapportDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Rapport introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public RapportDTO retrieve(
            @Parameter(description = "Identifiant du rapport", required = true)
            @PathVariable Long id) {
        return service.retrieve(id);
    }

    // Consulter tous les rapports
    @Operation(summary = "Lister tous les rapports")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des rapports recuperee"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public List<RapportDTO> retrieveAll() {
        return service.retrieveAll();
    }

    // Consulter les rapports d'un responsable
    @Operation(summary = "Lister les rapports d'un responsable")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rapports du responsable recuperes"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/responsable/{idResponsable}")
    public List<RapportDTO> retrieveByResponsable(
            @Parameter(description = "Identifiant interne du responsable qualite", required = true)
            @PathVariable Long idResponsable) {
        return service.retrieveByResponsable(idResponsable);
    }

    // Télécharger un rapport PDF
    @Operation(summary = "Telecharger un rapport PDF")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fichier PDF en piece jointe",
                    content = @Content(mediaType = "application/pdf")),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Rapport ou fichier PDF introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}/telechargement")
    public ResponseEntity<Resource> telechargerRapport(
            @Parameter(description = "Identifiant du rapport", required = true)
            @PathVariable Long id) {

        Resource fichier = service.telechargerRapport(id);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fichier.getFilename() + "\""
                )
                .body(fichier);
    }
}
