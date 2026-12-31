package com.agrilink.agriculturalmanagementservice.controller;

import com.agrilink.agriculturalmanagementservice.dto.RecolteCreationDTO;
import com.agrilink.agriculturalmanagementservice.dto.RecolteReponseDTO;
import com.agrilink.agriculturalmanagementservice.dto.RecolteStatutModificationDTO;
import com.agrilink.agriculturalmanagementservice.dto.ReservationQuantiteRequest;
import com.agrilink.agriculturalmanagementservice.dto.ReservationQuantiteResponse;
import com.agrilink.agriculturalmanagementservice.enums.StatutRecolte;
import com.agrilink.agriculturalmanagementservice.exception.DonneesInvalidesException;
import com.agrilink.agriculturalmanagementservice.exception.ErreurReponse;
import com.agrilink.agriculturalmanagementservice.service.RecolteService;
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
@RequestMapping("/api/ms2")
@Tag(name = "Récoltes", description = "Déclaration, suivi, changement de statut et réservation de stock des récoltes agricoles")
@SecurityRequirement(name = "bearerAuth")
public class RecolteController {

    private final RecolteService recolteService;

    public RecolteController(RecolteService recolteService) {
        this.recolteService = recolteService;
    }

    @Operation(summary = "Lister toutes les récoltes", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des récoltes récupérée avec succès"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide")
    })
    @GetMapping("/recoltes")
    public ResponseEntity<List<RecolteReponseDTO>> consulterToutesLesRecoltes() {
        List<RecolteReponseDTO> recoltes = recolteService.consulterToutesLesRecoltes();
        return ResponseEntity.ok(recoltes);
    }

    @Operation(summary = "Consulter une récolte par son identifiant", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Récolte trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecolteReponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "404", description = "Récolte introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/recoltes/{id}")
    public ResponseEntity<RecolteReponseDTO> consulterRecolteParId(
            @Parameter(description = "Identifiant UUID de la récolte", required = true) @PathVariable UUID id) {
        RecolteReponseDTO recolte = recolteService.consulterRecolteParId(id);
        return ResponseEntity.ok(recolte);
    }

    @Operation(summary = "Lister les récoltes d'un agriculteur", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des récoltes de l'agriculteur récupérée"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide")
    })
    @GetMapping("/recoltes/agriculteur/{agriculteurId}")
    public ResponseEntity<List<RecolteReponseDTO>> consulterRecoltesParAgriculteur(
            @Parameter(description = "Identifiant UUID de l'agriculteur", required = true) @PathVariable UUID agriculteurId) {
        List<RecolteReponseDTO> recoltes = recolteService.consulterRecoltesParAgriculteur(agriculteurId);
        return ResponseEntity.ok(recoltes);
    }

    @Operation(summary = "Lister les récoltes d'un produit", description = "Endpoint protégé (JWT Bearer).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des récoltes du produit récupérée"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide")
    })
    @GetMapping("/recoltes/produit/{produitId}")
    public ResponseEntity<List<RecolteReponseDTO>> consulterRecoltesParProduit(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID produitId) {
        List<RecolteReponseDTO> recoltes = recolteService.consulterRecoltesParProduit(produitId);
        return ResponseEntity.ok(recoltes);
    }

    @Operation(summary = "Déclarer une récolte pour un produit donné", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Récolte déclarée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecolteReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit (rôle AGRICULTEUR requis)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PostMapping("/products/{produitId}/recoltes")
    public ResponseEntity<RecolteReponseDTO> declarerRecoltePourProduit(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID produitId,
            @Valid @RequestBody RecolteCreationDTO dto) {
        RecolteCreationDTO dtoFinal = dto;
        if (dto.produitId() == null || !produitId.equals(dto.produitId())) {
            dtoFinal = new RecolteCreationDTO(
                    produitId,
                    dto.agriculteurId(),
                    dto.quantiteTotale(),
                    dto.dateRecolte(),
                    dto.dateDisponibilite(),
                    dto.description()
            );
        }

        RecolteReponseDTO nouvelleRecolte = recolteService.declarerRecolte(dtoFinal);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouvelleRecolte);
    }

    @Operation(summary = "Déclarer une nouvelle récolte", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Récolte déclarée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecolteReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit (rôle AGRICULTEUR requis)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PostMapping("/recoltes")
    public ResponseEntity<RecolteReponseDTO> declarerRecolte(@Valid @RequestBody RecolteCreationDTO dto) {
        RecolteReponseDTO nouvelleRecolte = recolteService.declarerRecolte(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouvelleRecolte);
    }

    @Operation(summary = "Modifier une récolte existante", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Récolte modifiée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecolteReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Récolte introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflit métier",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PutMapping("/recoltes/{id}")
    public ResponseEntity<RecolteReponseDTO> modifierRecolte(
            @Parameter(description = "Identifiant UUID de la récolte", required = true) @PathVariable UUID id,
            @Valid @RequestBody RecolteCreationDTO dto) {
        RecolteReponseDTO recolteModifiee = recolteService.modifierRecolte(id, dto);
        return ResponseEntity.ok(recolteModifiee);
    }

    @Operation(summary = "Modifier le statut d'une récolte", description = "Accepte le nouveau statut soit dans le corps JSON (`statut`), soit via le paramètre de requête `status`. Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut de la récolte mis à jour",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecolteReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Statut manquant ou invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Récolte introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Transition de statut invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PatchMapping("/recoltes/{id}/status")
    public ResponseEntity<RecolteReponseDTO> modifierStatutRecolte(
            @Parameter(description = "Identifiant UUID de la récolte", required = true) @PathVariable UUID id,
            @RequestBody(required = false) RecolteStatutModificationDTO body,
            @Parameter(description = "Nouveau statut (alternative au corps JSON)") @RequestParam(name = "status", required = false) StatutRecolte statusParam) {

        StatutRecolte statutFinal = null;
        if (body != null && body.statut() != null) {
            statutFinal = body.statut();
        } else if (statusParam != null) {
            statutFinal = statusParam;
        } else {
            throw new DonneesInvalidesException("Le statut de la récolte est obligatoire (via le corps JSON ou le paramètre 'status')");
        }

        RecolteReponseDTO recolteModifiee = recolteService.modifierStatutRecolte(id, statutFinal);
        return ResponseEntity.ok(recolteModifiee);
    }

    @Operation(summary = "Supprimer une récolte", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Récolte supprimée avec succès"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Récolte introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Récolte liée à des réservations existantes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @DeleteMapping("/recoltes/{id}")
    public ResponseEntity<Void> supprimerRecolte(
            @Parameter(description = "Identifiant UUID de la récolte", required = true) @PathVariable UUID id) {
        recolteService.supprimerRecolte(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Réserver une quantité sur une récolte", description = "Endpoint protégé (JWT Bearer) utilisé pour réserver une partie du stock d'une récolte (ex: MS5 Cooperative).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation effectuée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReservationQuantiteResponse.class))),
            @ApiResponse(responseCode = "400", description = "Quantité ou identifiants invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "404", description = "Récolte introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Stock insuffisant ou conflit de réservation",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PostMapping("/recoltes/{id}/reserver")
    public ResponseEntity<ReservationQuantiteResponse> reserverQuantite(
            @Parameter(description = "Identifiant UUID de la récolte", required = true) @PathVariable UUID id,
            @Valid @RequestBody ReservationQuantiteRequest request) {
        return ResponseEntity.ok(recolteService.reserverQuantite(id, request));
    }
}
