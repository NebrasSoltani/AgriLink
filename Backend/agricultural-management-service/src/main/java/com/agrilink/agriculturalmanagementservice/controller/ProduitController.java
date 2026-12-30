package com.agrilink.agriculturalmanagementservice.controller;

import com.agrilink.agriculturalmanagementservice.dto.ProduitCreationDTO;
import com.agrilink.agriculturalmanagementservice.dto.ProduitReponseDTO;
import com.agrilink.agriculturalmanagementservice.exception.ErreurReponse;
import com.agrilink.agriculturalmanagementservice.service.ProduitService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/ms2/products")
@Tag(name = "Produits", description = "Catalogue public en lecture et gestion protégée des produits agricoles et de leurs images Cloudinary")
public class ProduitController {

    private final ProduitService produitService;
    private final ObjectMapper objectMapper;

    public ProduitController(ProduitService produitService, ObjectMapper objectMapper) {
        this.produitService = produitService;
        this.objectMapper = objectMapper;
    }

    @Operation(summary = "Lister tous les produits agricoles", description = "Endpoint public (aucun JWT requis).")
    @ApiResponse(responseCode = "200", description = "Liste des produits récupérée avec succès")
    @GetMapping
    public ResponseEntity<List<ProduitReponseDTO>> consulterTousLesProduits() {
        List<ProduitReponseDTO> produits = produitService.consulterTousLesProduits();
        return ResponseEntity.ok(produits);
    }

    @Operation(summary = "Consulter un produit par son identifiant", description = "Endpoint public (aucun JWT requis).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit trouvé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProduitReponseDTO> consulterProduitParId(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID id) {
        ProduitReponseDTO produit = produitService.consulterProduitParId(id);
        return ResponseEntity.ok(produit);
    }

    /**
     * Création d'un produit en format standard JSON (sans image).
     */
    @Operation(summary = "Créer un produit (JSON)", description = "Création d'un produit agricole sans image. Endpoint protégé (JWT Bearer, rôle AGRICULTEUR).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit (rôle AGRICULTEUR requis)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProduitReponseDTO> creerProduit(@Valid @RequestBody ProduitCreationDTO dto) {
        ProduitReponseDTO nouveauProduit = produitService.creerProduit(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nouveauProduit);
    }

    /**
     * Création d'un produit avec photo optionnelle sur Cloudinary (Multipart).
     * Le champ "produit" est reçu comme texte JSON brut (pas besoin de Content-Type sur la partie).
     */
    @Operation(summary = "Créer un produit avec image (Multipart)", description = "Création d'un produit avec photo optionnelle stockée sur Cloudinary. Le champ `produit` contient le JSON brut de `ProduitCreationDTO`. Endpoint protégé (JWT Bearer, rôle AGRICULTEUR).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produit créé avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "JSON invalide ou fichier non conforme",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit (rôle AGRICULTEUR requis)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProduitReponseDTO> creerProduitAvecImage(
            @Parameter(description = "Objet JSON sérialisé correspondant à ProduitCreationDTO", required = true) @RequestPart("produit") String produitJson,
            @Parameter(description = "Fichier image optionnel (max 5 Mo)") @RequestPart(value = "image", required = false) MultipartFile image) {
        try {
            ProduitCreationDTO dto = objectMapper.readValue(produitJson, ProduitCreationDTO.class);
            ProduitReponseDTO nouveauProduit = produitService.creerProduit(dto, image);
            return ResponseEntity.status(HttpStatus.CREATED).body(nouveauProduit);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "JSON invalide pour le champ 'produit' : " + e.getOriginalMessage());
        }
    }

    /**
     * Modification d'un produit en format standard JSON.
     */
    @Operation(summary = "Modifier un produit (JSON)", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit mis à jour",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Données invalides",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProduitReponseDTO> modifierProduit(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID id,
            @Valid @RequestBody ProduitCreationDTO dto) {
        ProduitReponseDTO produitMisAJour = produitService.modifierProduit(id, dto);
        return ResponseEntity.ok(produitMisAJour);
    }

    /**
     * Modification d'un produit avec remplacement optionnel de la photo (Multipart).
     * Le champ "produit" est reçu comme texte JSON brut.
     */
    @Operation(summary = "Modifier un produit avec image (Multipart)", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produit mis à jour",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "JSON invalide ou fichier non conforme",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProduitReponseDTO> modifierProduitAvecImage(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID id,
            @Parameter(description = "Objet JSON sérialisé correspondant à ProduitCreationDTO", required = true) @RequestPart("produit") String produitJson,
            @Parameter(description = "Nouveau fichier image optionnel (max 5 Mo)") @RequestPart(value = "image", required = false) MultipartFile image) {
        try {
            ProduitCreationDTO dto = objectMapper.readValue(produitJson, ProduitCreationDTO.class);
            ProduitReponseDTO produitMisAJour = produitService.modifierProduit(id, dto, image);
            return ResponseEntity.ok(produitMisAJour);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "JSON invalide pour le champ 'produit' : " + e.getOriginalMessage());
        }
    }

    /**
     * Ajout ou remplacement dédié de la photo d'un produit existant.
     */
    @Operation(summary = "Ajouter ou remplacer l'image d'un produit", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image mise à jour avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Fichier image invalide",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @PutMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProduitReponseDTO> ajouterOuRemplacerImage(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID id,
            @Parameter(description = "Fichier image à uploader (max 5 Mo)", required = true) @RequestParam("image") MultipartFile image) {
        ProduitReponseDTO produitMisAJour = produitService.ajouterOuRemplacerImage(id, image);
        return ResponseEntity.ok(produitMisAJour);
    }

    /**
     * Suppression exclusive de la photo d'un produit.
     */
    @Operation(summary = "Supprimer l'image d'un produit", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Image supprimée avec succès",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProduitReponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @DeleteMapping("/{id}/image")
    public ResponseEntity<ProduitReponseDTO> supprimerImageProduit(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID id) {
        ProduitReponseDTO produitMisAJour = produitService.supprimerImageProduit(id);
        return ResponseEntity.ok(produitMisAJour);
    }

    @Operation(summary = "Supprimer un produit", description = "Endpoint protégé (JWT Bearer, rôle AGRICULTEUR propriétaire).")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produit supprimé avec succès"),
            @ApiResponse(responseCode = "401", description = "Jeton JWT absent ou invalide"),
            @ApiResponse(responseCode = "403", description = "Accès interdit",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "404", description = "Produit introuvable",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class))),
            @ApiResponse(responseCode = "409", description = "Produit lié à des récoltes ou offres existantes",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErreurReponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerProduit(
            @Parameter(description = "Identifiant UUID du produit", required = true) @PathVariable UUID id) {
        produitService.supprimerProduit(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lister les produits d'un agriculteur", description = "Endpoint public (aucun JWT requis).")
    @ApiResponse(responseCode = "200", description = "Liste des produits de l'agriculteur récupérée")
    @GetMapping("/agriculteur/{agriculteurId}")
    public ResponseEntity<List<ProduitReponseDTO>> consulterProduitsParAgriculteur(
            @Parameter(description = "Identifiant UUID de l'agriculteur", required = true) @PathVariable UUID agriculteurId) {
        List<ProduitReponseDTO> produits = produitService.consulterProduitsParAgriculteur(agriculteurId);
        return ResponseEntity.ok(produits);
    }
}
