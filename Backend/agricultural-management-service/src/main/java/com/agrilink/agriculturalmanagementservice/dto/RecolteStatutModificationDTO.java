package com.agrilink.agriculturalmanagementservice.dto;

import com.agrilink.agriculturalmanagementservice.enums.StatutRecolte;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Données pour modifier le statut d'une récolte")
public record RecolteStatutModificationDTO(
        @Schema(description = "Nouveau statut de la récolte", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Le statut de la récolte est obligatoire")
        StatutRecolte statut
) {}
