package com.agrilink.agriculturalmanagementservice.dto;

import com.agrilink.agriculturalmanagementservice.enums.Categorie;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Représentation d'un produit agricole")
public record ProduitReponseDTO(
        @Schema(description = "Identifiant unique du produit", example = "22222222-2222-2222-2222-222222222222")
        UUID id,
        @Schema(description = "Désignation du produit", example = "Tomates cerises bio")
        String designation,
        @Schema(description = "Description du produit", example = "Tomates cerises cultivées en agriculture biologique")
        String description,
        @Schema(description = "Catégorie du produit", example = "LEGUMES")
        Categorie categorie,
        @Schema(description = "Identifiant UUID de l'agriculteur créateur", example = "11111111-1111-1111-1111-111111111111")
        UUID creeParAgriculteurId,
        @Schema(description = "Date et heure de création", example = "2026-12-30T09:00:00")
        LocalDateTime dateCreation,
        @Schema(description = "URL publique de l'image Cloudinary (optionnelle)")
        String imageUrl,
        @Schema(description = "Identifiant public Cloudinary de l'image (optionnel)")
        String imagePublicId
) {
    /**
     * Constructeur de compatibilité sans informations d'image.
     */
    public ProduitReponseDTO(UUID id,
                             String designation,
                             String description,
                             Categorie categorie,
                             UUID creeParAgriculteurId,
                             LocalDateTime dateCreation) {
        this(id, designation, description, categorie, creeParAgriculteurId, dateCreation, null, null);
    }
}
