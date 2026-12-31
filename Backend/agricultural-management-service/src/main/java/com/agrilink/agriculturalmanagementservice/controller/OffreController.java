package com.agrilink.agriculturalmanagementservice.controller;

import com.agrilink.agriculturalmanagementservice.dto.OffreCreationDTO;
import com.agrilink.agriculturalmanagementservice.dto.OffreReponseDTO;
import com.agrilink.agriculturalmanagementservice.exception.ErreurReponse;
import com.agrilink.agriculturalmanagementservice.service.OffreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ms2/offers")
@Tag(name = "Offres", description = "Création, modification et cycle de vie des offres commerciales (rôle AGRICULTEUR requis pour les opérations d'écriture)")
@SecurityRequirement(name = "bearerAuth")
public class OffreController {

    private final OffreService offreService;

    public OffreController(OffreService offreService) {
        this.offreService = offreService;
    }

    @Operation(summary = "Créer une nouvelle offre", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Offre créée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit (rôle AGRICULTEUR requis)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflit métier",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PostMapping
    public ResponseEntity<OffreReponseDTO> creerOffre(@Valid @RequestBody OffreCreationDTO dto) {
        OffreReponseDTO nouvelleOffre = offreService.creerOffre(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouvelleOffre);
    }

    @Operation(summary = "Lister toutes les offres", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des offres récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide")
    })
    @GetMapping
    public ResponseEntity<List<OffreReponseDTO>> consulterOffres() {
        List<OffreReponseDTO> offres = offreService.consulterOffres();
        return ResponseEntity.ok(offres);
    }

    @Operation(summary = "Consulter une offre par son identifiant", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Offre trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "404", description = "Offre introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<OffreReponseDTO> consulterOffreParId(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id) {
        OffreReponseDTO offre = offreService.consulterOffreParId(id);
        return ResponseEntity.ok(offre);
    }

    @Operation(summary = "Lister les offres d'un agriculteur", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des offres de l'agriculteur récupérée"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide")
    })
    @GetMapping("/agriculteur/{agriculteurId}")
    public ResponseEntity<List<OffreReponseDTO>> consulterOffresParAgriculteur(
            @Parameter(description = "Identifiant UUID de l'agriculteur", required = true) @PathVariable UUID agriculteurId) {
        List<OffreReponseDTO> offres = offreService.consulterOffresParAgriculteur(agriculteurId);
        return ResponseEntity.ok(offres);
    }

    @Operation(summary = "Modifier une offre existante", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Offre modifiée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Offre introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflit métier",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<OffreReponseDTO> modifierOffre(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id,
            @Valid @RequestBody OffreCreationDTO dto) {
        OffreReponseDTO offreModifiee = offreService.modifierOffre(id, dto);
        return ResponseEntity.ok(offreModifiee);
    }

    @Operation(summary = "Publier une offre sur la marketplace", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Offre publiée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Offre introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Transition de statut invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PatchMapping("/{id}/publish")
    public ResponseEntity<OffreReponseDTO> publierOffre(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id) {
        OffreReponseDTO offrePubliee = offreService.publierOffre(id);
        return ResponseEntity.ok(offrePubliee);
    }

    @Operation(summary = "Retirer une offre de la marketplace", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Offre retirée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Offre introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Transition de statut invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PatchMapping("/{id}/withdraw")
    public ResponseEntity<OffreReponseDTO> retirerOffre(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id) {
        OffreReponseDTO offreRetiree = offreService.retirerOffre(id);
        return ResponseEntity.ok(offreRetiree);
    }

    @Operation(summary = "Archiver une offre", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Offre archivée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Offre introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Transition de statut invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PatchMapping("/{id}/archive")
    public ResponseEntity<OffreReponseDTO> archiverOffre(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id) {
        OffreReponseDTO offreArchivee = offreService.archiverOffre(id);
        return ResponseEntity.ok(offreArchivee);
    }

    @Operation(summary = "Supprimer une offre", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Offre supprimée avec succès"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Offre introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerOffre(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id) {
        offreService.supprimerOffre(id);
        return ResponseEntity.noContent().build();
    }
}
