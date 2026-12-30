
package com.agrilink.usermanagementservice.dto.response;

import com.agrilink.usermanagementservice.enumeration.UserRole;
import com.agrilink.usermanagementservice.enumeration.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resume d'un profil utilisateur pour la communication interne entre microservices")
public record UserSummaryResponse(
        @Schema(description = "Identifiant Keycloak de l'utilisateur", example = "a3f5c8e2-9d4b-4a1e-8c7d-1234567890ab")
        String keycloakId,
        @Schema(description = "Prenom", example = "Yosr")
        String firstName,
        @Schema(description = "Nom de famille", example = "Ben Ammar")
        String lastName,
        @Schema(description = "Numero de telephone", example = "22123456")
        String phone,
        @Schema(description = "Adresse", example = "Nabeul")
        String address,
        @Schema(description = "Role metier", example = "AGRICULTEUR")
        UserRole userRole,
        @Schema(description = "Statut du compte", example = "ACTIVE")
        UserStatus status
) {
}
