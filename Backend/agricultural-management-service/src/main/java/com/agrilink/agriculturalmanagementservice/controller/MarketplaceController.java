package com.agrilink.agriculturalmanagementservice.controller;

import com.agrilink.agriculturalmanagementservice.dto.OffreReponseDTO;
import com.agrilink.agriculturalmanagementservice.enums.Categorie;
import com.agrilink.agriculturalmanagementservice.exception.ErreurReponse;
import com.agrilink.agriculturalmanagementservice.service.OffreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/ms2/marketplace/offers")
@Tag(name = "Marketplace", description = "Consultation publique des offres publiées sur la marketplace AgriLink")
public class MarketplaceController {

    private final OffreService offreService;

    public MarketplaceController(OffreService offreService) {
        this.offreService = offreService;
    }

    @Operation(
            summary = "Consulter les offres de la marketplace",
            description = "Endpoint public (aucun JWT requis). Retourne une page d'offres filtrables par catégorie, fourchette de prix et agriculteur."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page d'offres récupérée avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres de filtre invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping
    public ResponseEntity<Page<OffreReponseDTO>> consulterOffresMarketplace(
            @Parameter(description = "Filtrer par catégorie de produit") @RequestParam(required = false) Categorie categorie,
            @Parameter(description = "Prix minimum", example = "1.0") @RequestParam(required = false) Double prixMin,
            @Parameter(description = "Prix maximum", example = "50.0") @RequestParam(required = false) Double prixMax,
            @Parameter(description = "Filtrer par identifiant UUID de l'agriculteur") @RequestParam(required = false) UUID agriculteurId,
            @ParameterObject @PageableDefault(size = 10, sort = "datePublication", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<OffreReponseDTO> offres = offreService.consulterOffresMarketplace(
                categorie,
                prixMin,
                prixMax,
                agriculteurId,
                pageable
        );
        return ResponseEntity.ok(offres);
    }

    @Operation(
            summary = "Consulter le détail d'une offre sur la marketplace",
            description = "Endpoint public (aucun JWT requis). Retourne les détails d'une offre publiée par son identifiant."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Offre trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = OffreReponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Offre introuvable ou non publiée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<OffreReponseDTO> consulterOffreMarketplaceParId(
            @Parameter(description = "Identifiant UUID de l'offre", required = true) @PathVariable UUID id) {
        OffreReponseDTO offre = offreService.consulterOffreMarketplaceParId(id);
        return ResponseEntity.ok(offre);
    }
}
