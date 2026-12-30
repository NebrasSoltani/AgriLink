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
import org.springframework.web.bind.annotation.*;

import tn.agrilink.backend.qualitycertificationservice.dto.ApiErrorResponse;
import tn.agrilink.backend.qualitycertificationservice.dto.ControleQualiteDTO;
import tn.agrilink.backend.qualitycertificationservice.dto.ChangerStatutControleDTO;
import tn.agrilink.backend.qualitycertificationservice.dto.RecolteRemoteDTO;
import tn.agrilink.backend.qualitycertificationservice.enums.TypeControle;
import tn.agrilink.backend.qualitycertificationservice.services.IControleQualiteService;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/qualite-agricole/controles")
@AllArgsConstructor
@Tag(name = "Controles Qualite", description = "Gestion des controles qualite et integration synchrone avec MS2")
@SecurityRequirement(name = "bearerAuth")
public class ControleQualiteController {

    // Service métier : gérer les contrôles qualité
    private final IControleQualiteService service;

    // Ajouter un contrôle
    @Operation(summary = "Creer un controle qualite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Controle qualite cree avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ControleQualiteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Regle metier non respectee ou donnees invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflit de concurrence ou doublon",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Microservice distant (MS1/MS2) indisponible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping
    public ControleQualiteDTO add(@RequestBody ControleQualiteDTO dto) {
        return service.add(dto);
    }

    // Consulter tous les contrôles
    @Operation(summary = "Lister tous les controles qualite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des controles recuperee"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public List<ControleQualiteDTO> retrieveAll() {
        return service.retrieveAll();
    }

    // Consulter un contrôle par ID
    @Operation(summary = "Consulter un controle qualite par ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Controle trouve",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ControleQualiteDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Controle introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ControleQualiteDTO retrieve(
            @Parameter(description = "Identifiant du controle qualite", required = true)
            @PathVariable Long id) {
        return service.retrieve(id);
    }

    // Modifier un contrôle
    @Operation(summary = "Modifier un controle qualite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Controle mis a jour",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ControleQualiteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Donnees ou regle metier invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Controle introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PutMapping("/{id}")
    public ControleQualiteDTO update(
            @Parameter(description = "Identifiant du controle qualite", required = true)
            @PathVariable Long id,
            @RequestBody ControleQualiteDTO dto) {
        return service.update(id, dto);
    }

    // Modifier le statut d'un contrôle
    @Operation(summary = "Changer le statut d'un controle qualite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut modifie avec succes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ControleQualiteDTO.class))),
            @ApiResponse(responseCode = "400", description = "Transition de statut invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Controle introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}/statut")
    public ControleQualiteDTO changerStatut(
            @Parameter(description = "Identifiant du controle qualite", required = true)
            @PathVariable Long id,
            @RequestBody ChangerStatutControleDTO dto) {
        return service.changerStatut(id, dto.getStatut());
    }

    // Annuler un contrôle
    @Operation(summary = "Annuler un controle qualite")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Controle annule avec succes"),
            @ApiResponse(responseCode = "400", description = "Annulation impossible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Controle introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PatchMapping("/{id}/annulation")
    public Map<String, String> cancel(
            @Parameter(description = "Identifiant du controle qualite", required = true)
            @PathVariable Long id) {

        service.cancel(id);

        return Map.of(
                "message",
                "Le contrôle a été annulé avec succès."
        );
    }

    // Consulter l'historique d'une récolte
    @Operation(summary = "Consulter l'historique des controles d'une recolte")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historique recupere"),
            @ApiResponse(responseCode = "400", description = "Parametre recolteId invalide ou manquant",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/historique")
    public List<ControleQualiteDTO> historique(
            @Parameter(description = "Identifiant UUID de la recolte", required = true)
            @RequestParam UUID recolteId) {
        return service.historique(recolteId);
    }

    // Récupérer les récoltes MS2 qui n'ont pas encore fait l'objet d'un contrôle
    @Operation(
            summary = "Lister les recoltes eligibles a un type de controle",
            description = "Interroge MS2 via OpenFeign et filtre les recoltes eligibles selon l'etape de controle demandee."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des recoltes eligibles recuperee"),
            @ApiResponse(responseCode = "400", description = "Type de controle invalide ou manquant",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Service MS2 indisponible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/recoltes-disponibles")
    public List<RecolteRemoteDTO> getRecoltesDisponiblesMS2(
            @Parameter(description = "Type de controle qualite", required = true)
            @RequestParam TypeControle type) {
        return service.getRecoltesDisponiblesMS2(type);
    }

    // COMMUNICATION SYNCHRONE OPENFEIGN : MS6 -> MS2
    @Operation(
            summary = "Consulter une recolte depuis MS2 (OpenFeign)",
            description = "Communication synchrone MS6 -> MS2 via le client RecolteClient."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Recolte recuperee depuis MS2",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecolteRemoteDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent, invalide ou expire",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Acces refuse",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Recolte introuvable dans MS2",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Service MS2 indisponible",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping("/recolte/{id}")
    public RecolteRemoteDTO consulterRecolteMS2(
            @Parameter(description = "Identifiant UUID de la recolte", required = true)
            @PathVariable("id") UUID id) {

        return service.consulterRecolteMS2(id);
    }
}
