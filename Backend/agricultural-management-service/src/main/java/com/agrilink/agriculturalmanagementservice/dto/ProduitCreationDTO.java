package com.agrilink.agriculturalmanagementservice.dto;

import com.agrilink.agriculturalmanagementservice.enums.Categorie;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.UUID;

@Schema(description = "Données requises pour créer ou modifier un produit agricole")
public record ProduitCreationDTO(

        @Schema(description = "Désignation du produit (max 120 caractères)", example = "Tomates cerises bio", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "La désignation est obligatoire")
        @Size(max = 120,
                message = "La désignation ne doit pas dépasser 120 caractères")
        String designation,

        @Schema(description = "Description détaillée du produit (max 500 caractères)", example = "Tomates cerises cultivées en agriculture biologique", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "La description est obligatoire")
        @Size(max = 500,
                message = "La description ne doit pas dépasser 500 caractères")
        String description,

        @Schema(description = "Catégorie du produit agricole", example = "LEGUMES", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "La catégorie est obligatoire")
        Categorie categorie,

        @Schema(description = "Identifiant UUID de l'agriculteur propriétaire", example = "11111111-1111-1111-1111-111111111111", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "L'identifiant de l'agriculteur est obligatoire")
        UUID creeParAgriculteurId

) {}